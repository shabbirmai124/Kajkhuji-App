package com.kajkhujibd.app.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.kajkhujibd.app.data.ai.BilingualJdDraft
import com.kajkhujibd.app.data.ai.KajKhujiAiService
import com.kajkhujibd.app.data.ai.ParsedCvResult
import com.kajkhujibd.app.data.cv.PrintableCvGenerator
import com.kajkhujibd.app.data.local.OfflineCircularDatabase
import com.kajkhujibd.app.data.local.SavedCircularEntity
import com.kajkhujibd.app.data.remote.ApplicationDoc
import com.kajkhujibd.app.data.remote.AuditLogDoc
import com.kajkhujibd.app.data.remote.CareerPostDoc
import com.kajkhujibd.app.data.remote.CompanyDoc
import com.kajkhujibd.app.data.remote.EncryptedMessageDoc
import com.kajkhujibd.app.data.remote.JobDoc
import com.kajkhujibd.app.data.remote.KajKhujiRepository
import com.kajkhujibd.app.data.remote.NetworkConnectionDoc
import com.kajkhujibd.app.data.remote.PaymentRecordDoc
import com.kajkhujibd.app.data.remote.PostCommentDoc
import com.kajkhujibd.app.data.remote.PublicProfileDoc
import com.kajkhujibd.app.data.remote.SavedAlertDoc
import com.kajkhujibd.app.data.remote.ScamReportDoc
import com.kajkhujibd.app.data.remote.SeekerProfileDoc
import com.kajkhujibd.app.data.remote.SkillBadgeDoc
import com.kajkhujibd.app.data.remote.TimelineLogDoc
import com.kajkhujibd.app.data.remote.UserAccountDoc
import com.kajkhujibd.app.data.remote.UserDeviceSessionDoc
import com.kajkhujibd.app.data.remote.UserPrivateInfoDoc
import com.kajkhujibd.app.security.E2eeCryptoManager
import com.kajkhujibd.app.security.LocalSecurityPrefs
import com.kajkhujibd.app.security.PdfSanitizer
import com.kajkhujibd.app.security.TinkEncryptedStore
import com.kajkhujibd.shared.domain.MatchScoreBreakdown
import com.kajkhujibd.shared.domain.MatchScoreCalculator
import com.kajkhujibd.shared.i18n.AppLanguage
import com.kajkhujibd.shared.model.ApplicationStage
import com.kajkhujibd.shared.model.CompanyVerificationStatus
import com.kajkhujibd.shared.model.JobStatus
import com.kajkhujibd.shared.model.PaymentGateway
import com.kajkhujibd.shared.model.PaymentProductType
import com.kajkhujibd.shared.model.UserRole
import com.kajkhujibd.shared.validation.BangladeshValidators
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "KajKhujiViewModel"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

data class JobFilterState(
    val query: String = "",
    val tab: String = "RECOMMENDED", // RECOMMENDED, NEAR_ME, FRESHER, PART_TIME, REMOTE, GOVT_BANK
    val division: String = "",
    val district: String = "",
    val thanaArea: String = "",
    val category: String = "ALL",
    val workplaceType: String = "ALL",
    val employmentType: String = "ALL",
    val minSalaryBdt: Int = 0,
    val fastResponderOnly: Boolean = false,
    val pageLimit: Int = 20
)

class KajKhujiViewModel(
    private val appContext: Context,
    private val repository: KajKhujiRepository,
    private val secureStore: TinkEncryptedStore,
    private val aiService: KajKhujiAiService,
    val currentUserId: String
) : ViewModel() {

    val isAdmin: Boolean = repository.isCurrentUserAdmin()

    val prefs: StateFlow<LocalSecurityPrefs> = secureStore.prefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = LocalSecurityPrefs()
    )

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _filterState = MutableStateFlow(JobFilterState())
    val filterState: StateFlow<JobFilterState> = _filterState.asStateFlow()

    private val _cvParseState = MutableStateFlow<AiTaskState<ParsedCvResult>>(AiTaskState.Idle)
    val cvParseState: StateFlow<AiTaskState<ParsedCvResult>> = _cvParseState.asStateFlow()

    private val _jdDraftState = MutableStateFlow<AiTaskState<BilingualJdDraft>>(AiTaskState.Idle)
    val jdDraftState: StateFlow<AiTaskState<BilingualJdDraft>> = _jdDraftState.asStateFlow()

    private val _offlineCirculars = MutableStateFlow<List<SavedCircularEntity>>(emptyList())
    val offlineCirculars: StateFlow<List<SavedCircularEntity>> = _offlineCirculars.asStateFlow()

    private var offlineDb: OfflineCircularDatabase? = null

    private fun <T> Flow<T>.toSafeUiState(initial: UiState<T> = UiState.Loading): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to sync data"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initial)

    val userAccount: StateFlow<UiState<UserAccountDoc?>> =
        repository.observeUserAccount(currentUserId).toSafeUiState()

    val privateInfo: StateFlow<UiState<UserPrivateInfoDoc?>> =
        repository.observePrivateInfo(currentUserId).toSafeUiState()

    val deviceSessions: StateFlow<UiState<List<UserDeviceSessionDoc>>> =
        repository.observeDeviceSessions(currentUserId).toSafeUiState()

    val seekerProfile: StateFlow<UiState<SeekerProfileDoc?>> =
        repository.observeSeekerProfile(currentUserId).toSafeUiState()

    val skillBadges: StateFlow<UiState<List<SkillBadgeDoc>>> =
        repository.observeSkillBadges(currentUserId).toSafeUiState()

    val savedAlerts: StateFlow<UiState<List<SavedAlertDoc>>> =
        repository.observeSavedAlerts(currentUserId).toSafeUiState()

    val publishedJobs: StateFlow<UiState<List<JobDoc>>> =
        repository.observePublishedJobs(currentUserId).toSafeUiState()

    val seekerApplications: StateFlow<UiState<List<ApplicationDoc>>> =
        repository.observeSeekerApplications(currentUserId).toSafeUiState()

    val myCompanies: StateFlow<UiState<List<CompanyDoc>>> =
        repository.observeMyCompanies(currentUserId).toSafeUiState()

    val myEmployerJobs: StateFlow<UiState<List<JobDoc>>> =
        repository.observeMyEmployerJobs(currentUserId).toSafeUiState()

    val employerApplications: StateFlow<UiState<List<ApplicationDoc>>> =
        repository.observeEmployerApplications(currentUserId).toSafeUiState()

    val myPayments: StateFlow<UiState<List<PaymentRecordDoc>>> =
        repository.observeMyPayments(currentUserId).toSafeUiState()

    // LinkedIn-style Hybrid Professional Network & Career Feed streams
    val careerPosts: StateFlow<UiState<List<CareerPostDoc>>> =
        repository.observeCareerPosts(currentUserId).toSafeUiState()

    val publicProfiles: StateFlow<UiState<List<PublicProfileDoc>>> =
        repository.observePublicProfiles(currentUserId).toSafeUiState()

    val verifiedCompanies: StateFlow<UiState<List<CompanyDoc>>> =
        repository.observeVerifiedCompanies(currentUserId).toSafeUiState()

    val myConnections: StateFlow<UiState<List<NetworkConnectionDoc>>> =
        repository.observeMyConnections(currentUserId).toSafeUiState()

    // Admin streams (collected only when admin panel is active)
    val adminCompanies: StateFlow<UiState<List<CompanyDoc>>> =
        if (isAdmin) repository.observeAllCompaniesForAdmin(currentUserId).toSafeUiState()
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminJobs: StateFlow<UiState<List<JobDoc>>> =
        if (isAdmin) repository.observeAllJobsForAdmin(currentUserId).toSafeUiState()
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminScamReports: StateFlow<UiState<List<ScamReportDoc>>> =
        if (isAdmin) repository.observeScamReportsForAdmin(currentUserId).toSafeUiState()
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminPayments: StateFlow<UiState<List<PaymentRecordDoc>>> =
        if (isAdmin) repository.observeAllPaymentsForAdmin(currentUserId).toSafeUiState()
        else MutableStateFlow(UiState.Success(emptyList()))

    val adminAuditLogs: StateFlow<UiState<List<AuditLogDoc>>> =
        if (isAdmin) repository.observeAuditLogsForAdmin(currentUserId).toSafeUiState()
        else MutableStateFlow(UiState.Success(emptyList()))

    init {
        bootstrapIdentityAndOfflineDb()
    }

    private fun bootstrapIdentityAndOfflineDb() {
        viewModelScope.launch {
            val currentPrefs = secureStore.prefsFlow.first()
            var pubKey = currentPrefs.e2eePublicKeyBase64
            if (currentPrefs.e2eePrivateKeyBase64.isBlank() || pubKey.isBlank()) {
                val kp = withContext(Dispatchers.Default) { E2eeCryptoManager.generateIdentityKeyPair() }
                secureStore.saveE2eeKeys(kp.privateKeyBase64, kp.publicKeyBase64)
                pubKey = kp.publicKeyBase64
            }
            val sessionId = secureStore.getOrCreateDeviceSessionId()
            val firebaseUser = Firebase.auth.currentUser
            repository.ensureUserAccountInitialized(
                displayName = firebaseUser?.displayName ?: "KajKhuji User",
                email = firebaseUser?.email ?: "",
                preferredLanguage = currentPrefs.language.name,
                publicKeyBase64 = pubKey,
                deviceSessionId = sessionId
            )

            // Initialize Room + SQLCipher offline circular cache
            runCatching {
                val passphrase = secureStore.getOrCreateDbPassphrase()
                val db = OfflineCircularDatabase.getInstance(appContext, passphrase)
                offlineDb = db
                db.savedCircularDao().observeAll().collect { list ->
                    _offlineCirculars.value = list
                }
            }.onFailure { err ->
                Log.e(TAG, "Offline DB init failed", err)
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            secureStore.toggleLanguage()
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            secureStore.setDarkMode(enabled)
        }
    }

    fun setDataSaverMode(enabled: Boolean) {
        viewModelScope.launch {
            secureStore.setDataSaverMode(enabled)
        }
    }

    fun switchRole(role: UserRole) {
        if (role == UserRole.SUPER_ADMIN && !isAdmin) {
            showToast("Super Admin access requires authorized administrator credentials.")
            return
        }
        viewModelScope.launch {
            secureStore.setActiveRole(role)
        }
    }

    fun updateFilter(transform: (JobFilterState) -> JobFilterState) {
        _filterState.value = transform(_filterState.value)
    }

    fun calculateMatch(job: JobDoc, profile: SeekerProfileDoc?): MatchScoreBreakdown {
        return MatchScoreCalculator.calculate(
            seekerSkills = profile?.skills ?: emptyList(),
            requiredSkills = job.requiredSkills,
            seekerExperienceMonths = profile?.totalExperienceMonths ?: 0,
            minExperienceMonths = job.minExperienceMonths,
            seekerExpectedSalaryMinBdt = profile?.expectedSalaryMinBdt,
            jobSalaryMaxBdt = job.salaryMaxBdt,
            seekerDivision = profile?.division,
            seekerDistrict = profile?.district,
            seekerThana = profile?.thanaArea,
            jobDivision = job.division,
            jobDistrict = job.district,
            jobThana = job.thanaArea,
            isRemote = job.workplaceType == "REMOTE_BD" || job.workplaceType == "REMOTE_GLOBAL"
        )
    }

    // --- Offline Commute Circular Storage (Room + SQLCipher) ---

    fun toggleSaveJobOffline(job: JobDoc) {
        viewModelScope.launch(Dispatchers.IO) {
            val dao = offlineDb?.savedCircularDao() ?: return@launch
            val alreadySaved = _offlineCirculars.value.any { it.jobId == job.id }
            if (alreadySaved) {
                dao.deleteById(job.id)
                _toastMessage.value = "Removed from offline storage."
            } else {
                dao.upsert(
                    SavedCircularEntity(
                        jobId = job.id,
                        titleEn = job.titleEn,
                        titleBn = job.titleBn,
                        companyNameEn = job.companyNameEn,
                        companyNameBn = job.companyNameBn,
                        sourceType = job.sourceType,
                        category = job.category,
                        division = job.division,
                        district = job.district,
                        thanaArea = job.thanaArea,
                        workplaceType = job.workplaceType,
                        employmentType = job.employmentType,
                        salaryMinBdt = job.salaryMinBdt,
                        salaryMaxBdt = job.salaryMaxBdt,
                        currency = job.currency,
                        salaryPeriod = job.salaryPeriod,
                        descriptionEn = job.descriptionEn,
                        descriptionBn = job.descriptionBn,
                        circularReferenceNo = job.circularReferenceNo,
                        officialPortalUrl = job.officialPortalUrl,
                        deadlineEpochMs = job.deadlineEpochMs,
                        savedAtEpochMs = System.currentTimeMillis()
                    )
                )
                _toastMessage.value = "Saved encrypted offline for commute reading."
            }
        }
    }

    fun removeOfflineCircular(jobId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val dao = offlineDb?.savedCircularDao() ?: return@launch
            dao.deleteById(jobId)
            _toastMessage.value = "Removed circular from offline storage."
        }
    }

    fun applySavedAlert(alert: SavedAlertDoc) {
        _filterState.value = JobFilterState(
            query = alert.keyword,
            tab = if (alert.fresherOnly) "FRESHER" else "RECOMMENDED",
            district = alert.district,
            thanaArea = alert.thanaArea,
            category = alert.category.ifBlank { "ALL" },
            minSalaryBdt = alert.minSalaryBdt
        )
        showToast("Applied alert: ${alert.label}")
    }

    // --- Seeker Actions ---

    fun saveProfile(profile: SeekerProfileDoc, phone: String = "", securityPin: String = "") {
        viewModelScope.launch {
            val earnedBadges = (skillBadges.value as? UiState.Success)?.data
                ?.filter { it.passed }
                ?.map { it.badgeTitleEn }
                .orEmpty()
            val res = repository.saveSeekerProfile(profile, earnedBadges)
            if (res.isFailure) {
                showToast(res.exceptionOrNull()?.localizedMessage ?: "Failed to save profile")
                return@launch
            }
            if (phone.isNotBlank() || securityPin.isNotBlank()) {
                var blob: String? = null
                var salt: String? = null
                if (securityPin.isNotBlank()) {
                    val pinCheck = BangladeshValidators.validateSecurityPin(securityPin)
                    if (!pinCheck.isValid) {
                        showToast(pinCheck.errorEn ?: "Weak 6-digit PIN")
                        return@launch
                    }
                    val currentPriv = prefs.value.e2eePrivateKeyBase64
                    if (currentPriv.isNotBlank()) {
                        val wrapped = withContext(Dispatchers.Default) {
                            E2eeCryptoManager.wrapPrivateKeyWithPin(currentPriv, securityPin)
                        }
                        blob = wrapped.encryptedBlobBase64
                        salt = wrapped.saltBase64
                    }
                }
                val piiRes = repository.savePhoneAndPinBackup(
                    phoneNumber = phone,
                    email = Firebase.auth.currentUser?.email ?: "",
                    encryptedKeyBlob = blob,
                    keySalt = salt,
                    publicKeyBase64 = prefs.value.e2eePublicKeyBase64
                )
                if (piiRes.isFailure) {
                    showToast(piiRes.exceptionOrNull()?.localizedMessage ?: "Failed to save phone/PIN")
                    return@launch
                }
            }
            showToast("Profile & security settings saved.")
        }
    }

    fun restoreE2eeKeyWithPin(pin: String, onRestored: () -> Unit = {}) {
        val account = (userAccount.value as? UiState.Success)?.data
        val blob = account?.encryptedKeyBackupBlob.orEmpty()
        val salt = account?.keyBackupSalt.orEmpty()
        val pubKey = account?.publicIdentityKey.orEmpty()
        if (blob.isBlank() || salt.isBlank()) {
            showToast("No cloud PIN key backup found on this account yet.")
            return
        }
        viewModelScope.launch {
            val restoredPrivate = withContext(Dispatchers.Default) {
                E2eeCryptoManager.unwrapPrivateKeyWithPin(blob, salt, pin.trim())
            }
            if (restoredPrivate.isNullOrBlank()) {
                showToast("Incorrect 6-digit PIN — could not decrypt E2EE key backup.")
            } else {
                val effectivePub = pubKey.ifBlank { prefs.value.e2eePublicKeyBase64 }
                secureStore.saveE2eeKeys(restoredPrivate, effectivePub)
                showToast("E2EE private key restored securely on this device!")
                onRestored()
            }
        }
    }

    fun parsePdfCvWithAi(uri: Uri) {
        viewModelScope.launch {
            _cvParseState.value = AiTaskState.Loading
            val sanitized = withContext(Dispatchers.IO) {
                PdfSanitizer.validateAndExtractPdf(appContext, uri, maxSizeBytes = 2L * 1024L * 1024L)
            }
            if (!sanitized.isValid) {
                val msg = if (prefs.value.language == AppLanguage.BN) sanitized.errorBn else sanitized.errorEn
                _cvParseState.value = AiTaskState.Error(msg ?: "Invalid PDF file")
                return@launch
            }
            val result = aiService.parseCvText(sanitized.extractedText)
            _cvParseState.value = result.fold(
                onSuccess = { AiTaskState.Success(it) },
                onFailure = { AiTaskState.Error(it.localizedMessage ?: "CV parsing failed") }
            )
        }
    }

    fun parseRawCvTextWithAi(rawText: String) {
        if (rawText.trim().length < 20) {
            _cvParseState.value = AiTaskState.Error("Please enter at least 20 characters of CV details to parse.")
            return
        }
        viewModelScope.launch {
            _cvParseState.value = AiTaskState.Loading
            val result = aiService.parseCvText(rawText)
            _cvParseState.value = result.fold(
                onSuccess = { AiTaskState.Success(it) },
                onFailure = { AiTaskState.Error(it.localizedMessage ?: "CV parsing failed") }
            )
        }
    }

    fun resetCvParseState() {
        _cvParseState.value = AiTaskState.Idle
    }

    fun generatePrintablePdfCv(context: Context) {
        val profile = (seekerProfile.value as? UiState.Success)?.data
        if (profile == null) {
            showToast("Please save your profile first to generate your printable 1-page PDF CV.")
            return
        }
        val pii = (privateInfo.value as? UiState.Success)?.data
        val badges = (skillBadges.value as? UiState.Success)?.data ?: emptyList()
        val result = PrintableCvGenerator.generateAndSharePdfCv(
            context = context,
            profile = profile,
            email = pii?.email?.ifBlank { Firebase.auth.currentUser?.email.orEmpty() } ?: "",
            phone = pii?.phoneNumber ?: "",
            badges = badges
        )
        result.fold(
            onSuccess = { showToast("Printable 1-page PDF CV generated with QR verification.") },
            onFailure = { showToast(it.localizedMessage ?: "Could not generate PDF CV") }
        )
    }

    fun applyToJob(job: JobDoc, screeningAnswers: List<String>, onSuccess: () -> Unit = {}) {
        val profile = (seekerProfile.value as? UiState.Success)?.data ?: SeekerProfileDoc(
            userId = currentUserId,
            fullNameEn = Firebase.auth.currentUser?.displayName ?: "KajKhuji Candidate",
            division = "Dhaka",
            district = "Dhaka",
            thanaArea = "Mirpur",
            highestEducation = "BACHELORS"
        )
        val pii = (privateInfo.value as? UiState.Success)?.data
        val badges = (skillBadges.value as? UiState.Success)?.data ?: emptyList()
        val match = calculateMatch(job, profile)

        viewModelScope.launch {
            val res = repository.submitApplication(
                job = job,
                profile = profile,
                privateInfo = pii,
                earnedBadges = badges,
                matchScore = match.totalScore,
                screeningAnswers = screeningAnswers,
                myPublicKeyBase64 = prefs.value.e2eePublicKeyBase64
            )
            res.fold(
                onSuccess = {
                    showToast("Applied! Privacy Shield is active until shortlisted.")
                    onSuccess()
                },
                onFailure = { showToast(it.localizedMessage ?: "Application failed") }
            )
        }
    }

    fun confirmInterview(application: ApplicationDoc) {
        val pii = (privateInfo.value as? UiState.Success)?.data
        viewModelScope.launch {
            val res = repository.confirmInterviewAndShareContact(
                application = application,
                phone = pii?.phoneNumber?.ifBlank { "+8801700000000" } ?: "+8801700000000",
                email = pii?.email?.ifBlank { Firebase.auth.currentUser?.email.orEmpty() } ?: "",
                myPublicKeyBase64 = prefs.value.e2eePublicKeyBase64
            )
            res.fold(
                onSuccess = { showToast("Attendance confirmed & contact unlocked for HR.") },
                onFailure = { showToast(it.localizedMessage ?: "Failed to confirm") }
            )
        }
    }

    fun submitQuizResult(slug: String, titleEn: String, titleBn: String, scorePercent: Int, passed: Boolean) {
        viewModelScope.launch {
            val res = repository.recordSkillQuizAttempt(slug, titleEn, titleBn, scorePercent, passed)
            res.fold(
                onSuccess = {
                    showToast(
                        if (passed) "Verified Skill Badge earned ($scorePercent%)!"
                        else "Score $scorePercent%. 30-day anti-cheat cooldown recorded."
                    )
                },
                onFailure = { showToast(it.localizedMessage ?: "Could not save quiz attempt") }
            )
        }
    }

    fun saveCustomAlert(label: String) {
        val f = _filterState.value
        viewModelScope.launch {
            val res = repository.createSavedAlert(
                label = label.ifBlank { "${f.category} ${f.thanaArea.ifBlank { f.district.ifBlank { "Bangladesh" } }}" },
                keyword = f.query,
                district = f.district,
                thanaArea = f.thanaArea,
                category = f.category,
                minSalaryBdt = f.minSalaryBdt,
                fresherOnly = f.tab == "FRESHER"
            )
            res.fold(
                onSuccess = { showToast("Instant Job Alert saved!") },
                onFailure = { showToast(it.localizedMessage ?: "Failed to save alert") }
            )
        }
    }

    fun deleteAlert(alertId: String) {
        viewModelScope.launch {
            repository.deleteSavedAlert(alertId)
        }
    }

    fun reportScam(job: JobDoc, reasonCode: String, details: String) {
        viewModelScope.launch {
            val res = repository.submitScamReport(job, reasonCode, details)
            res.fold(
                onSuccess = { showToast("Scam report logged for emergency Super Admin review.") },
                onFailure = { showToast(it.localizedMessage ?: "Report failed") }
            )
        }
    }

    fun revokeSession(sessionId: String) {
        viewModelScope.launch {
            val res = repository.revokeDeviceSession(sessionId)
            res.fold(
                onSuccess = { showToast("Device session revoked remotely.") },
                onFailure = { showToast(it.localizedMessage ?: "Revoke failed") }
            )
        }
    }

    // --- Employer ATS & AI Drafting Actions ---

    fun registerCompany(
        nameEn: String,
        nameBn: String,
        industry: String,
        size: String,
        division: String,
        district: String,
        thanaArea: String,
        streetAddress: String,
        contactPerson: String,
        tradeLicense: String,
        etin: String,
        docName: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.submitCompanyVerification(
                companyNameEn = nameEn,
                companyNameBn = nameBn,
                industry = industry,
                companySize = size,
                division = division,
                district = district,
                thanaArea = thanaArea,
                streetAddress = streetAddress,
                contactPersonName = contactPerson,
                tradeLicenseNumber = tradeLicense,
                etinNumber = etin,
                licenseDocName = docName
            )
            res.fold(
                onSuccess = {
                    showToast("Company submitted for Admin Trade License verification (PENDING_REVIEW).")
                    onSuccess()
                },
                onFailure = { showToast(it.localizedMessage ?: "Company registration failed") }
            )
        }
    }

    fun draftBilingualJdWithAi(notes: String, category: String) {
        if (notes.trim().length < 10) {
            _jdDraftState.value = AiTaskState.Error("Enter brief bullet points about the role first.")
            return
        }
        viewModelScope.launch {
            _jdDraftState.value = AiTaskState.Loading
            val res = aiService.draftBilingualJobDescription(notes, category)
            _jdDraftState.value = res.fold(
                onSuccess = { AiTaskState.Success(it) },
                onFailure = { AiTaskState.Error(it.localizedMessage ?: "Bilingual AI drafting failed") }
            )
        }
    }

    fun resetJdDraftState() {
        _jdDraftState.value = AiTaskState.Idle
    }

    fun createJob(
        company: CompanyDoc,
        titleEn: String,
        titleBn: String,
        category: String,
        workplaceType: String,
        employmentType: String,
        division: String,
        district: String,
        thanaArea: String,
        salaryMinBdt: Int,
        salaryMaxBdt: Int,
        currency: String,
        salaryPeriod: String,
        minExperienceMonths: Int,
        fresherFriendly: Boolean,
        vacancies: Int,
        descriptionEn: String,
        descriptionBn: String,
        requiredSkills: List<String>,
        screeningQuestions: List<String>,
        deadlineDays: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.createEmployerJob(
                company, titleEn, titleBn, category, workplaceType, employmentType,
                division, district, thanaArea, salaryMinBdt, salaryMaxBdt, currency,
                salaryPeriod, minExperienceMonths, fresherFriendly, vacancies,
                descriptionEn, descriptionBn, requiredSkills, screeningQuestions, deadlineDays
            )
            res.fold(
                onSuccess = {
                    val live = company.verificationStatus == CompanyVerificationStatus.VERIFIED_BADGE.name
                    showToast(
                        if (live) "Job published live with Verified Employer Shield!"
                        else "Job saved in PENDING_APPROVAL until Admin verifies your company."
                    )
                    onSuccess()
                },
                onFailure = { showToast(it.localizedMessage ?: "Failed to create job") }
            )
        }
    }

    fun onEmployerPreviewCandidateCv(application: ApplicationDoc) {
        if (application.currentStage == ApplicationStage.APPLIED.name) {
            viewModelScope.launch {
                repository.markApplicationCvViewed(application)
            }
        }
    }

    fun updateApplicantStage(
        application: ApplicationDoc,
        stage: ApplicationStage,
        rejectionReason: String = "",
        interviewType: String = "",
        interviewDateIso: String = "",
        interviewLocation: String = ""
    ) {
        viewModelScope.launch {
            val res = repository.updateApplicationStageByEmployer(
                application = application,
                targetStage = stage,
                employerPublicKeyBase64 = prefs.value.e2eePublicKeyBase64,
                politeRejectionReason = rejectionReason,
                interviewType = interviewType,
                interviewScheduledAtIso = interviewDateIso,
                interviewLocation = interviewLocation
            )
            res.fold(
                onSuccess = { showToast("Candidate moved to ${stage.name}") },
                onFailure = { showToast(it.localizedMessage ?: "Failed to update stage") }
            )
        }
    }

    fun saveHrNotes(applicationId: String, note: String, stars: Int) {
        viewModelScope.launch {
            val res = repository.saveEmployerHrNotes(applicationId, note, stars)
            res.fold(
                onSuccess = { showToast("Internal HR note & rating saved.") },
                onFailure = { showToast(it.localizedMessage ?: "Failed to save note") }
            )
        }
    }

    fun triggerGhostJobAudit(job: JobDoc, unreadAgeDays: Int) {
        viewModelScope.launch {
            val res = repository.runGhostJobAuditOnJob(job, unreadAgeDays)
            res.fold(
                onSuccess = {
                    showToast(
                        if (unreadAgeDays > 14) "14-Day Ghost-Job Law enforced: job auto-paused & HR response rate adjusted."
                        else "Ghost-Job audit passed."
                    )
                },
                onFailure = { showToast(it.localizedMessage ?: "Audit failed") }
            )
        }
    }

    fun initiatePayment(
        companyId: String,
        jobId: String?,
        productType: PaymentProductType,
        gateway: PaymentGateway,
        onCreated: (PaymentRecordDoc) -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.initiateCatalogPayment(companyId, jobId, productType, gateway)
            res.fold(
                onSuccess = {
                    showToast("Order ${it.tranId} created (৳${it.amountBdt}). Awaiting gateway verification.")
                    onCreated(it)
                },
                onFailure = { showToast(it.localizedMessage ?: "Payment initiation failed") }
            )
        }
    }

    // --- True E2EE Messaging ---

    fun observeTimeline(application: ApplicationDoc): Flow<List<TimelineLogDoc>> =
        repository.observeTimelineForParticipant(application, currentUserId)

    fun observeEncryptedMessages(application: ApplicationDoc): Flow<List<EncryptedMessageDoc>> =
        repository.observeEncryptedMessages(application, currentUserId)

    fun decryptMessage(application: ApplicationDoc, msg: EncryptedMessageDoc): String {
        val myPriv = prefs.value.e2eePrivateKeyBase64
        if (myPriv.isBlank()) return "[Local E2EE key missing]"
        val peerPub = if (application.seekerUserId == currentUserId) {
            application.employerPublicKey
        } else {
            application.candidatePublicKey
        }
        return E2eeCryptoManager.decryptMessage(
            ciphertextBase64 = msg.ciphertextBase64,
            ivNonceBase64 = msg.ivNonceBase64,
            senderPublicKeyBase64 = msg.senderPublicKeyBase64,
            myPrivateKeyBase64 = myPriv,
            peerPublicKeyBase64 = peerPub,
            conversationId = application.id
        )
    }

    fun sendE2eeMessage(
        application: ApplicationDoc,
        plaintext: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val text = plaintext.trim()
        if (text.isBlank()) {
            onComplete(false)
            return
        }
        viewModelScope.launch {
            try {
                val myPriv = prefs.value.e2eePrivateKeyBase64
                val myPub = prefs.value.e2eePublicKeyBase64
                val peerPub = if (application.seekerUserId == currentUserId) {
                    application.employerPublicKey
                } else {
                    application.candidatePublicKey
                }
                val payload = withContext(Dispatchers.Default) {
                    E2eeCryptoManager.encryptMessage(
                        plaintext = text,
                        myPrivateKeyBase64 = myPriv,
                        myPublicKeyBase64 = myPub,
                        peerPublicKeyBase64 = peerPub,
                        conversationId = application.id
                    )
                }
                val res = repository.sendEncryptedMessage(application, payload)
                res.fold(
                    onSuccess = { onComplete(true) },
                    onFailure = {
                        showToast(it.localizedMessage ?: "Encrypted message failed")
                        onComplete(false)
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showToast(e.localizedMessage ?: "Encryption failed")
                onComplete(false)
            }
        }
    }

    // --- Super Admin Control Room Actions ---

    fun adminVerifyCompany(companyId: String, status: CompanyVerificationStatus, reason: String = "") {
        viewModelScope.launch {
            val res = repository.adminVerifyCompany(companyId, status, reason)
            res.fold(
                onSuccess = { showToast("Company status updated -> ${status.name}") },
                onFailure = { showToast(it.localizedMessage ?: "Admin update failed") }
            )
        }
    }

    fun adminPublishGovtCircular(
        titleEn: String,
        titleBn: String,
        orgEn: String,
        orgBn: String,
        division: String,
        district: String,
        thanaArea: String,
        salaryMin: Int,
        salaryMax: Int,
        vacancies: Int,
        refNo: String,
        portalUrl: String,
        ageLimit: String,
        feeBdt: Int,
        descEn: String,
        descBn: String,
        deadlineDays: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.publishGovtBankCircular(
                titleEn, titleBn, orgEn, orgBn, division, district, thanaArea,
                salaryMin, salaryMax, vacancies, refNo, portalUrl, ageLimit,
                feeBdt, descEn, descBn, deadlineDays
            )
            res.fold(
                onSuccess = {
                    showToast("Official Govt/Bank circular published live!")
                    onSuccess()
                },
                onFailure = { showToast(it.localizedMessage ?: "Publish failed") }
            )
        }
    }

    fun adminResolveScam(report: ScamReportDoc, freezeJob: Boolean) {
        viewModelScope.launch {
            val res = repository.adminResolveScamReport(report, freezeJob)
            res.fold(
                onSuccess = { showToast(if (freezeJob) "Scam job frozen!" else "Report dismissed.") },
                onFailure = { showToast(it.localizedMessage ?: "Action failed") }
            )
        }
    }

    fun adminSettlePayment(payment: PaymentRecordDoc, newStatus: String) {
        viewModelScope.launch {
            val res = repository.adminSettlePayment(payment, newStatus)
            res.fold(
                onSuccess = { showToast("Payment ${payment.tranId} updated -> $newStatus") },
                onFailure = { showToast(it.localizedMessage ?: "Settlement failed") }
            )
        }
    }

    fun adminUpdateJobStatus(jobId: String, status: JobStatus) {
        viewModelScope.launch {
            val res = repository.adminUpdateJobStatus(jobId, status)
            res.fold(
                onSuccess = { showToast("Job updated -> ${status.name}") },
                onFailure = { showToast(it.localizedMessage ?: "Update failed") }
            )
        }
    }

    fun adminSeedVerifiedCatalog() {
        viewModelScope.launch {
            val res = repository.adminSeedOfficialBangladeshCatalog()
            res.fold(
                onSuccess = { showToast("Published $it verified Bangladesh jobs, circulars & community posts.") },
                onFailure = { showToast(it.localizedMessage ?: "Seed failed") }
            )
        }
    }

    // --- LinkedIn-Style Hybrid Feed & Professional Network Actions ---

    fun publishCareerPost(postType: String, bodyEn: String, bodyBn: String, tagsCsv: String, onSuccess: () -> Unit = {}) {
        val profile = (seekerProfile.value as? UiState.Success)?.data
        val userName = profile?.fullNameEn?.ifBlank { null }
            ?: Firebase.auth.currentUser?.displayName
            ?: "KajKhuji Member"
        val headline = profile?.headlineEn?.ifBlank { null }
            ?: profile?.skills?.take(3)?.joinToString(" • ")?.ifBlank { null }
            ?: "KajKhuji Professional • Bangladesh"
        val roleName = prefs.value.activeRole.name
        val tags = tagsCsv.split(",", " ").map { it.trim().removePrefix("#") }.filter { it.isNotBlank() }

        viewModelScope.launch {
            val res = repository.createCareerPost(
                authorName = userName,
                authorHeadline = headline,
                authorRole = roleName,
                postType = postType,
                bodyEn = bodyEn,
                bodyBn = bodyBn,
                tags = tags
            )
            res.fold(
                onSuccess = {
                    showToast("Post published to KajKhuji Career Feed!")
                    onSuccess()
                },
                onFailure = { showToast(it.localizedMessage ?: "Could not publish post") }
            )
        }
    }

    fun toggleLikePost(post: CareerPostDoc) {
        viewModelScope.launch {
            repository.toggleLikeCareerPost(post)
        }
    }

    fun deleteCareerPost(postId: String) {
        viewModelScope.launch {
            val res = repository.deleteCareerPost(postId)
            res.fold(
                onSuccess = { showToast("Post removed from Career Feed.") },
                onFailure = { showToast(it.localizedMessage ?: "Could not delete post") }
            )
        }
    }

    fun observePostComments(postId: String): Flow<List<PostCommentDoc>> =
        repository.observePostComments(postId, currentUserId)

    fun addPostComment(post: CareerPostDoc, text: String, onSent: () -> Unit = {}) {
        val profile = (seekerProfile.value as? UiState.Success)?.data
        val userName = profile?.fullNameEn?.ifBlank { null }
            ?: Firebase.auth.currentUser?.displayName
            ?: "KajKhuji Member"
        val headline = profile?.headlineEn?.ifBlank { null } ?: "KajKhuji Member"
        viewModelScope.launch {
            val res = repository.addPostComment(post, userName, headline, text)
            res.fold(
                onSuccess = { onSent() },
                onFailure = { showToast(it.localizedMessage ?: "Comment failed") }
            )
        }
    }

    fun toggleConnectPerson(person: PublicProfileDoc, currentlyConnected: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleNetworkConnection(
                targetId = person.userId,
                targetType = "PERSON",
                targetName = person.fullNameEn,
                targetSubtitle = person.headlineEn,
                targetLocation = "${person.thanaArea}, ${person.district}",
                currentlyConnected = currentlyConnected
            )
            res.fold(
                onSuccess = { connected ->
                    showToast(if (connected) "Connected with ${person.fullNameEn}!" else "Removed connection.")
                },
                onFailure = { showToast(it.localizedMessage ?: "Connection action failed") }
            )
        }
    }

    fun toggleFollowCompany(company: CompanyDoc, currentlyFollowing: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleNetworkConnection(
                targetId = company.id,
                targetType = "COMPANY",
                targetName = company.companyNameEn,
                targetSubtitle = "${company.industry} • ${company.hrResponseRatePercent}% HR Response",
                targetLocation = "${company.thanaArea}, ${company.district}",
                currentlyConnected = currentlyFollowing
            )
            res.fold(
                onSuccess = { following ->
                    showToast(if (following) "Following ${company.companyNameEn} for live job alerts!" else "Unfollowed ${company.companyNameEn}.")
                },
                onFailure = { showToast(it.localizedMessage ?: "Follow action failed") }
            )
        }
    }

    fun endorsePeer(person: PublicProfileDoc) {
        viewModelScope.launch {
            val res = repository.endorsePeerProfile(person.userId, person.endorsementCount)
            res.fold(
                onSuccess = { showToast("Endorsed ${person.fullNameEn}'s verified skills!") },
                onFailure = { showToast(it.localizedMessage ?: "Endorsement failed") }
            )
        }
    }
}
