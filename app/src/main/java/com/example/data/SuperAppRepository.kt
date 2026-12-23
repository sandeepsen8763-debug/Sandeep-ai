package com.example.data

import kotlinx.coroutines.flow.Flow

class SuperAppRepository(private val dao: AppDao) {

    val profile: Flow<UserProfileEntity?> = dao.observeProfile()
    val tracks: Flow<List<TrackEntity>> = dao.observeTracks()
    val playlists: Flow<List<PlaylistEntity>> = dao.observePlaylists()
    val jobs: Flow<List<JobEntity>> = dao.observeJobs()
    val applications: Flow<List<JobApplicationEntity>> = dao.observeApplications()
    val creatorContent: Flow<List<CreatorContentEntity>> = dao.observeCreatorContent()
    val transactions: Flow<List<WalletTransactionEntity>> = dao.observeTransactions()
    val referrals: Flow<List<ReferralEntity>> = dao.observeReferrals()
    val managedUsers: Flow<List<ManagedUserEntity>> = dao.observeManagedUsers()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()

    suspend fun ensureSeeded() {
        if (dao.getProfileOnce() != null) return
        val now = System.currentTimeMillis()
        val day = 86_400_000L

        dao.upsertProfile(
            UserProfileEntity(
                id = 1,
                displayName = "Sandeep",
                handle = "@founder.global",
                email = "founder@yourbrand.app",
                role = "Admin",
                bio = "Building the next-gen International AI Super Platform for creators, freelancers & innovators.",
                country = "Global • Remote",
                personalPhotoUri = null,
                walletBalance = 2480.50,
                totalEarned = 6920.75,
                referralEarnings = 3140.25,
                jobEarnings = 2410.00,
                creatorEarnings = 1370.50,
                pendingWithdrawals = 350.00,
                referralCode = "YB-GLOBAL50",
                notificationsEnabled = true,
                twoFactorEnabled = true,
                privateProfile = false,
                aiPersonalization = true
            )
        )

        val tracks = listOf(
            TrackEntity(
                title = "Neon Dynasty",
                artist = "Aether Pulse",
                album = "Obsidian Horizon",
                genre = "Synthwave",
                licenseType = "Licensed Global",
                durationSec = 214,
                isFavorite = true,
                playCount = 12480,
                status = "Licensed",
                baseFreqHz = 220f,
                artAccentIndex = 0,
                createdAt = now - day * 1
            ),
            TrackEntity(
                title = "Midnight Tokyo Drift",
                artist = "Sora Tanaka",
                album = "Violet Frequencies",
                genre = "Electronic",
                licenseType = "Licensed Global",
                durationSec = 198,
                isFavorite = true,
                playCount = 9840,
                status = "Licensed",
                baseFreqHz = 246.94f,
                artAccentIndex = 1,
                createdAt = now - day * 2
            ),
            TrackEntity(
                title = "Astral Work Session",
                artist = "Lumen Labs",
                album = "Deep Focus Vol. 4",
                genre = "Ambient",
                licenseType = "CC-BY-4.0",
                durationSec = 264,
                isFavorite = false,
                playCount = 7310,
                status = "Active",
                baseFreqHz = 196f,
                artAccentIndex = 2,
                createdAt = now - day * 3
            ),
            TrackEntity(
                title = "Dubai Skyline Echo",
                artist = "Zayd & Mira",
                album = "Global Beats",
                genre = "Afro-Electronic",
                licenseType = "Licensed Global",
                durationSec = 205,
                isFavorite = false,
                playCount = 6120,
                status = "Licensed",
                baseFreqHz = 261.63f,
                artAccentIndex = 3,
                createdAt = now - day * 4
            ),
            TrackEntity(
                title = "Velvet Orbit",
                artist = "Kira Vance",
                album = "Nebula Sessions",
                genre = "Lo-Fi Sci-Fi",
                licenseType = "Creator Original",
                durationSec = 176,
                isFavorite = false,
                playCount = 3980,
                status = "Pending Review",
                baseFreqHz = 174.61f,
                artAccentIndex = 4,
                createdAt = now - day * 5
            )
        )
        dao.insertTracks(tracks)

        dao.insertPlaylists(
            listOf(
                PlaylistEntity(
                    name = "Global Focus Flow",
                    description = "Curated dark ambient & synthwave for deep work",
                    trackIdsCsv = "1,3,5",
                    createdAt = now - day * 2
                ),
                PlaylistEntity(
                    name = "Licensed Hits 2026",
                    description = "Cleared for creator reels, streams & podcasts",
                    trackIdsCsv = "1,2,4",
                    createdAt = now - day * 5
                )
            )
        )

        dao.insertJobs(
            listOf(
                JobEntity(
                    title = "Senior UI/UX Designer (Dark Mode SaaS)",
                    company = "Nexora Labs",
                    region = "Remote • UK / Global",
                    budget = 1450.0,
                    category = "Design",
                    workType = "Freelance",
                    description = "Craft a glassmorphic obsidian design system with mobile and desktop responsive specs.",
                    status = "Open",
                    postedBy = "Nexora Labs",
                    applicantsCount = 14,
                    createdAt = now - day * 1
                ),
                JobEntity(
                    title = "Audio Mastering & Spatial Mix Engineer",
                    company = "Solstice Records",
                    region = "Remote • Singapore",
                    budget = 620.0,
                    category = "Audio & Music",
                    workType = "Freelance",
                    description = "Master a 5-track international electronic EP for streaming platforms (-14 LUFS).",
                    status = "Open",
                    postedBy = "Solstice Records",
                    applicantsCount = 7,
                    createdAt = now - day * 2
                ),
                JobEntity(
                    title = "Multilingual AI Prompt Evaluator",
                    company = "Veritas Global",
                    region = "Remote • Worldwide",
                    budget = 180.0,
                    category = "AI & Data",
                    workType = "Online Task",
                    description = "Evaluate 60 multilingual assistant responses for clarity, tone, and factual safety.",
                    status = "Open",
                    postedBy = "Veritas Global",
                    applicantsCount = 32,
                    createdAt = now - day * 2
                ),
                JobEntity(
                    title = "Kotlin Compose Performance Engineer",
                    company = "Vortex Systems",
                    region = "Remote • Germany / Global",
                    budget = 3200.0,
                    category = "Development",
                    workType = "Remote Full-Time",
                    description = "Optimize adaptive tablet layouts, smooth 120Hz animations, and offline caching.",
                    status = "Open",
                    postedBy = "Vortex Systems",
                    applicantsCount = 9,
                    createdAt = now - day * 3
                ),
                JobEntity(
                    title = "Short-Form Creator Video Editor",
                    company = "Orbit Media",
                    region = "Remote • Dubai / UAE",
                    budget = 390.0,
                    category = "Marketing",
                    workType = "Online Task",
                    description = "Edit 6 vertical neon-styled launch reels (30s each) with licensed platform tracks.",
                    status = "Open",
                    postedBy = "Orbit Media",
                    applicantsCount = 18,
                    createdAt = now - day * 4
                )
            )
        )

        dao.insertApplications(
            listOf(
                JobApplicationEntity(
                    jobId = 2,
                    jobTitle = "Audio Mastering & Spatial Mix Engineer",
                    company = "Solstice Records",
                    applicantName = "Sandeep",
                    proposal = "Ready to deliver mastered stems within 48 hours with spatial balance.",
                    submissionNote = "Uploaded v1 stereo masters for Track 1 & 2.",
                    status = "Submitted",
                    payoutAmount = 620.0,
                    createdAt = now - day * 1
                ),
                JobApplicationEntity(
                    jobId = 3,
                    jobTitle = "Multilingual AI Prompt Evaluator",
                    company = "Veritas Global",
                    applicantName = "Sandeep",
                    proposal = "Completed previous evaluation batches with 98% QA accuracy.",
                    submissionNote = "Batch #14 verified and accepted.",
                    status = "Approved",
                    payoutAmount = 180.0,
                    createdAt = now - day * 3
                )
            )
        )

        dao.insertContents(
            listOf(
                CreatorContentEntity(
                    title = "Future of AI Audio Studios",
                    creatorName = "Sandeep",
                    contentType = "VIDEO",
                    description = "4K walkthrough of dark obsidian sound engineering and spatial mixing.",
                    status = "Published",
                    likes = 1420,
                    views = 18600,
                    revenueGenerated = 640.50,
                    createdAt = now - day * 1
                ),
                CreatorContentEntity(
                    title = "Midnight Synth Loop Pack",
                    creatorName = "Sandeep",
                    contentType = "AUDIO",
                    description = "Royalty-cleared purple synth loops for creators worldwide.",
                    status = "Published",
                    likes = 980,
                    views = 11240,
                    revenueGenerated = 490.00,
                    createdAt = now - day * 2
                ),
                CreatorContentEntity(
                    title = "Minimalist Glass UI Concept Pack",
                    creatorName = "Maya Chen",
                    contentType = "IMAGE",
                    description = "Neon purple mobile dashboard showcase submitted for featuring.",
                    status = "Pending Review",
                    likes = 310,
                    views = 2850,
                    revenueGenerated = 240.00,
                    createdAt = now - day * 3
                )
            )
        )

        dao.insertTransactions(
            listOf(
                WalletTransactionEntity(
                    title = "50% Referral Share • Elena K.",
                    category = "Referral",
                    amount = 425.00,
                    status = "Completed",
                    gateway = "Internal Ledger",
                    referenceCode = "REF-99421",
                    createdAt = now - day * 1
                ),
                WalletTransactionEntity(
                    title = "Job Payout • Veritas Global",
                    category = "Job Payout",
                    amount = 180.00,
                    status = "Completed",
                    gateway = "Internal Ledger",
                    referenceCode = "JOB-88210",
                    createdAt = now - day * 2
                ),
                WalletTransactionEntity(
                    title = "Creator Studio Revenue • Q4",
                    category = "Earning",
                    amount = 640.50,
                    status = "Completed",
                    gateway = "Internal Ledger",
                    referenceCode = "CRT-77301",
                    createdAt = now - day * 3
                ),
                WalletTransactionEntity(
                    title = "International Withdrawal • Wise",
                    category = "Withdrawal",
                    amount = -350.00,
                    status = "Pending",
                    gateway = "Wise",
                    referenceCode = "WDR-66012",
                    createdAt = now - day * 1
                ),
                WalletTransactionEntity(
                    title = "50% Referral Share • Arjun M.",
                    category = "Referral",
                    amount = 310.25,
                    status = "Completed",
                    gateway = "Internal Ledger",
                    referenceCode = "REF-55190",
                    createdAt = now - day * 5
                )
            )
        )

        dao.insertReferrals(
            listOf(
                ReferralEntity(
                    referredName = "Elena K.",
                    region = "Germany",
                    status = "Active",
                    commissionRate = 50,
                    earnedAmount = 1420.00,
                    joinedAt = now - day * 14
                ),
                ReferralEntity(
                    referredName = "Arjun M.",
                    region = "India",
                    status = "Active",
                    commissionRate = 50,
                    earnedAmount = 980.25,
                    joinedAt = now - day * 22
                ),
                ReferralEntity(
                    referredName = "Lucas Vance",
                    region = "United States",
                    status = "Active",
                    commissionRate = 50,
                    earnedAmount = 740.00,
                    joinedAt = now - day * 30
                ),
                ReferralEntity(
                    referredName = "Nadia Al-Mansoor",
                    region = "UAE",
                    status = "Pending KYC",
                    commissionRate = 50,
                    earnedAmount = 0.0,
                    joinedAt = now - day * 2
                )
            )
        )

        dao.insertManagedUsers(
            listOf(
                ManagedUserEntity(
                    name = "Sandeep",
                    email = "founder@yourbrand.app",
                    role = "Admin",
                    status = "Active",
                    earnedTotal = 6920.75,
                    country = "Global"
                ),
                ManagedUserEntity(
                    name = "Elena K.",
                    email = "elena.k@studio.de",
                    role = "Creator",
                    status = "Active",
                    earnedTotal = 2840.00,
                    country = "Germany"
                ),
                ManagedUserEntity(
                    name = "Arjun M.",
                    email = "arjun.m@workhub.in",
                    role = "Worker",
                    status = "Active",
                    earnedTotal = 1960.50,
                    country = "India"
                ),
                ManagedUserEntity(
                    name = "Solstice Records",
                    email = "ops@solstice.sg",
                    role = "Employer",
                    status = "Active",
                    earnedTotal = 11200.00,
                    country = "Singapore"
                ),
                ManagedUserEntity(
                    name = "Maya Chen",
                    email = "maya@glassui.co",
                    role = "Creator",
                    status = "Active",
                    earnedTotal = 1480.00,
                    country = "Canada"
                )
            )
        )

        dao.insertNotifications(
            listOf(
                NotificationEntity(
                    title = "50% Referral Commission Credited",
                    body = "You earned \$425.00 from Elena K.'s Creator Studio payout.",
                    category = "Wallet",
                    isRead = false,
                    createdAt = now - day * 1
                ),
                NotificationEntity(
                    title = "New Submission Ready for Review",
                    body = "Maya Chen uploaded 'Minimalist Glass UI Concept Pack' to Creator Studio.",
                    category = "Admin",
                    isRead = false,
                    createdAt = now - day * 2
                ),
                NotificationEntity(
                    title = "Withdrawal Queued via Wise",
                    body = "Your \$350.00 transfer (WDR-66012) is pending admin approval.",
                    category = "Wallet",
                    isRead = false,
                    createdAt = now - day * 2
                ),
                NotificationEntity(
                    title = "Job Approved • \$180.00 Paid",
                    body = "Veritas Global approved Batch #14 and credited your wallet.",
                    category = "Jobs",
                    isRead = true,
                    createdAt = now - day * 3
                )
            )
        )
    }

    // Profile
    suspend fun updateProfile(profile: UserProfileEntity) {
        dao.upsertProfile(profile)
    }

    suspend fun updatePersonalPhoto(uri: String?) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(personalPhotoUri = uri))
    }

    // Music
    suspend fun toggleFavorite(track: TrackEntity) {
        dao.updateTrack(track.copy(isFavorite = !track.isFavorite))
    }

    suspend fun incrementPlayCount(track: TrackEntity) {
        dao.updateTrack(track.copy(playCount = track.playCount + 1))
    }

    suspend fun addUploadedTrack(
        title: String,
        artist: String,
        album: String,
        genre: String,
        audioUri: String?
    ) {
        dao.insertTrack(
            TrackEntity(
                title = title.trim(),
                artist = artist.trim().ifEmpty { "Independent Creator" },
                album = album.trim().ifEmpty { "Single" },
                genre = genre.trim().ifEmpty { "Electronic" },
                licenseType = "Creator Original",
                durationSec = 180,
                isFavorite = false,
                isUserUploaded = true,
                audioUri = audioUri,
                playCount = 0,
                status = "Pending Review",
                baseFreqHz = 233.08f,
                artAccentIndex = (title.length % 5)
            )
        )
        dao.insertNotification(
            NotificationEntity(
                title = "Track Uploaded",
                body = "'$title' added to your library and queued for licensing review.",
                category = "Music"
            )
        )
    }

    suspend fun createPlaylist(name: String, description: String, trackIds: List<Int>) {
        dao.insertPlaylist(
            PlaylistEntity(
                name = name.trim(),
                description = description.trim().ifEmpty { "Custom playlist" },
                trackIdsCsv = trackIds.joinToString(",")
            )
        )
    }

    suspend fun setTrackStatus(track: TrackEntity, newStatus: String) {
        val license = when (newStatus) {
            "Licensed" -> "Licensed Global"
            "Suspended" -> "Under Review"
            else -> track.licenseType
        }
        dao.updateTrack(track.copy(status = newStatus, licenseType = license))
    }

    suspend fun deleteTrack(id: Int) {
        dao.deleteTrackById(id)
    }

    // Jobs
    suspend fun postJob(
        title: String,
        company: String,
        region: String,
        budget: Double,
        category: String,
        workType: String,
        description: String
    ) {
        dao.insertJob(
            JobEntity(
                title = title.trim(),
                company = company.trim(),
                region = region.trim().ifEmpty { "Remote • Global" },
                budget = budget,
                category = category,
                workType = workType,
                description = description.trim(),
                status = "Open",
                postedBy = company.trim()
            )
        )
        dao.insertNotification(
            NotificationEntity(
                title = "New Job Posted",
                body = "'$title' is now live in the International Marketplace.",
                category = "Jobs"
            )
        )
    }

    suspend fun applyForJob(job: JobEntity, applicantName: String, proposal: String) {
        dao.insertApplication(
            JobApplicationEntity(
                jobId = job.id,
                jobTitle = job.title,
                company = job.company,
                applicantName = applicantName,
                proposal = proposal.trim(),
                status = "Applied",
                payoutAmount = job.budget
            )
        )
        dao.updateJob(job.copy(applicantsCount = job.applicantsCount + 1))
        dao.insertNotification(
            NotificationEntity(
                title = "Application Submitted",
                body = "Applied to '${job.title}' at ${job.company}.",
                category = "Jobs"
            )
        )
    }

    suspend fun submitWork(application: JobApplicationEntity, note: String) {
        dao.updateApplication(
            application.copy(submissionNote = note.trim(), status = "Submitted")
        )
        dao.insertNotification(
            NotificationEntity(
                title = "Work Submitted",
                body = "Deliverable sent for '${application.jobTitle}'. Waiting for approval.",
                category = "Jobs"
            )
        )
    }

    suspend fun approveApplicationAndPay(application: JobApplicationEntity) {
        if (application.status == "Approved") return
        dao.updateApplication(application.copy(status = "Approved"))
        creditWallet(
            title = "Job Payout • ${application.company}",
            category = "Job Payout",
            amount = application.payoutAmount,
            referencePrefix = "JOB"
        )
    }

    suspend fun updateJobStatus(job: JobEntity, status: String) {
        dao.updateJob(job.copy(status = status))
    }

    suspend fun deleteJob(id: Int) {
        dao.deleteJobById(id)
    }

    // Creator Studio
    suspend fun uploadCreatorContent(
        title: String,
        creatorName: String,
        contentType: String,
        description: String,
        mediaUri: String?
    ) {
        dao.insertContent(
            CreatorContentEntity(
                title = title.trim(),
                creatorName = creatorName,
                contentType = contentType,
                description = description.trim(),
                mediaUri = mediaUri,
                status = "Pending Review"
            )
        )
        dao.insertNotification(
            NotificationEntity(
                title = "$contentType Uploaded to Studio",
                body = "'$title' submitted and awaiting creator moderation.",
                category = "Studio"
            )
        )
    }

    suspend fun likeContent(content: CreatorContentEntity) {
        dao.updateContent(content.copy(likes = content.likes + 1, views = content.views + 3))
    }

    suspend fun updateContentStatus(content: CreatorContentEntity, status: String) {
        dao.updateContent(content.copy(status = status))
    }

    suspend fun deleteContent(id: Int) {
        dao.deleteContentById(id)
    }

    // Wallet & Withdrawals
    suspend fun requestWithdrawal(amount: Double, gateway: String): Result<Unit> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        if (amount <= 0.0) return Result.failure(IllegalArgumentException("Enter an amount greater than 0."))
        if (amount > profile.walletBalance) {
            return Result.failure(IllegalArgumentException("Insufficient available balance."))
        }
        val ref = "WDR-${(10000..99999).random()}"
        dao.upsertProfile(
            profile.copy(
                walletBalance = profile.walletBalance - amount,
                pendingWithdrawals = profile.pendingWithdrawals + amount
            )
        )
        dao.insertTransaction(
            WalletTransactionEntity(
                title = "International Withdrawal • $gateway",
                category = "Withdrawal",
                amount = -amount,
                status = "Pending",
                gateway = gateway,
                referenceCode = ref
            )
        )
        dao.insertNotification(
            NotificationEntity(
                title = "Withdrawal Requested",
                body = "Requested \$${String.format("%.2f", amount)} via $gateway ($ref).",
                category = "Wallet"
            )
        )
        return Result.success(Unit)
    }

    suspend fun resolveWithdrawal(tx: WalletTransactionEntity, approve: Boolean) {
        if (tx.status != "Pending" || tx.category != "Withdrawal") return
        val profile = dao.getProfileOnce() ?: return
        val absAmount = kotlin.math.abs(tx.amount)
        if (approve) {
            dao.updateTransaction(tx.copy(status = "Completed"))
            dao.upsertProfile(
                profile.copy(pendingWithdrawals = (profile.pendingWithdrawals - absAmount).coerceAtLeast(0.0))
            )
            dao.insertNotification(
                NotificationEntity(
                    title = "Withdrawal Approved",
                    body = "\$${String.format("%.2f", absAmount)} via ${tx.gateway} marked Completed.",
                    category = "Wallet"
                )
            )
        } else {
            dao.updateTransaction(tx.copy(status = "Rejected"))
            dao.upsertProfile(
                profile.copy(
                    walletBalance = profile.walletBalance + absAmount,
                    pendingWithdrawals = (profile.pendingWithdrawals - absAmount).coerceAtLeast(0.0)
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    title = "Withdrawal Rejected & Refunded",
                    body = "\$${String.format("%.2f", absAmount)} returned to your wallet balance.",
                    category = "Wallet"
                )
            )
        }
    }

    suspend fun simulateReferralBonus(name: String, region: String, partnerRevenue: Double) {
        val commission = partnerRevenue * 0.50
        dao.insertReferral(
            ReferralEntity(
                referredName = name.trim().ifEmpty { "Global Partner" },
                region = region.trim().ifEmpty { "Worldwide" },
                status = "Active",
                commissionRate = 50,
                earnedAmount = commission
            )
        )
        creditWallet(
            title = "50% Referral Share • ${name.trim().ifEmpty { "Partner" }}",
            category = "Referral",
            amount = commission,
            referencePrefix = "REF"
        )
    }

    private suspend fun creditWallet(
        title: String,
        category: String,
        amount: Double,
        referencePrefix: String
    ) {
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(
            profile.copy(
                walletBalance = profile.walletBalance + amount,
                totalEarned = profile.totalEarned + amount,
                referralEarnings = if (category == "Referral") profile.referralEarnings + amount else profile.referralEarnings,
                jobEarnings = if (category == "Job Payout") profile.jobEarnings + amount else profile.jobEarnings,
                creatorEarnings = if (category == "Earning") profile.creatorEarnings + amount else profile.creatorEarnings
            )
        )
        dao.insertTransaction(
            WalletTransactionEntity(
                title = title,
                category = category,
                amount = amount,
                status = "Completed",
                gateway = "Internal Ledger",
                referenceCode = "$referencePrefix-${(10000..99999).random()}"
            )
        )
        dao.insertNotification(
            NotificationEntity(
                title = "Wallet Credited • \$${String.format("%.2f", amount)}",
                body = title,
                category = "Wallet"
            )
        )
    }

    // Admin Users
    suspend fun toggleUserStatus(user: ManagedUserEntity) {
        val next = if (user.status == "Active") "Suspended" else "Active"
        dao.updateManagedUser(user.copy(status = next))
    }

    suspend fun cycleUserRole(user: ManagedUserEntity) {
        val roles = listOf("Creator", "Worker", "Employer", "Admin")
        val nextIndex = (roles.indexOf(user.role) + 1) % roles.size
        dao.updateManagedUser(user.copy(role = roles[nextIndex]))
    }

    // Notifications
    suspend fun markAllNotificationsRead() {
        dao.markAllNotificationsRead()
    }
}
