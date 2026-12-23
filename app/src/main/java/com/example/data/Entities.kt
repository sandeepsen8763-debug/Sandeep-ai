package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val handle: String,
    val email: String,
    val role: String, // Creator, Worker, Employer, Admin
    val bio: String,
    val country: String,
    val personalPhotoUri: String?,
    val walletBalance: Double,
    val totalEarned: Double,
    val referralEarnings: Double,
    val jobEarnings: Double,
    val creatorEarnings: Double,
    val pendingWithdrawals: Double,
    val referralCode: String,
    val notificationsEnabled: Boolean,
    val twoFactorEnabled: Boolean,
    val privateProfile: Boolean,
    val aiPersonalization: Boolean
)

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val licenseType: String, // Licensed Global, CC-BY-4.0, Creator Original, Pending Review
    val durationSec: Int,
    val isFavorite: Boolean = false,
    val isUserUploaded: Boolean = false,
    val audioUri: String? = null,
    val playCount: Int = 0,
    val status: String = "Active", // Active, Licensed, Pending Review, Suspended
    val baseFreqHz: Float = 220f,
    val artAccentIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val trackIdsCsv: String, // comma-separated TrackEntity IDs
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val company: String,
    val region: String,
    val budget: Double,
    val category: String, // AI & Data, Design, Audio & Music, Development, Marketing, Micro-Task
    val workType: String, // Freelance, Remote Full-Time, Online Task
    val description: String,
    val status: String = "Open", // Open, In Review, Closed
    val postedBy: String,
    val applicantsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "job_applications")
data class JobApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jobId: Int,
    val jobTitle: String,
    val company: String,
    val applicantName: String,
    val proposal: String,
    val submissionNote: String = "",
    val status: String = "Applied", // Applied, Submitted, Approved, Rejected
    val payoutAmount: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "creator_content")
data class CreatorContentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val creatorName: String,
    val contentType: String, // VIDEO, AUDIO, IMAGE
    val description: String,
    val mediaUri: String? = null,
    val status: String = "Pending Review", // Published, Pending Review, Rejected
    val likes: Int = 0,
    val views: Int = 0,
    val revenueGenerated: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // Earning, Referral, Job Payout, Withdrawal
    val amount: Double, // positive for credit, negative for withdrawal
    val status: String, // Completed, Pending, Rejected
    val gateway: String, // Internal Ledger, Wise, PayPal, Global Bank Wire, UPI International
    val referenceCode: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "referrals")
data class ReferralEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val referredName: String,
    val region: String,
    val status: String, // Active, Pending KYC
    val commissionRate: Int = 50,
    val earnedAmount: Double,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "managed_users")
data class ManagedUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val role: String, // Creator, Worker, Employer, Admin
    val status: String, // Active, Suspended
    val earnedTotal: Double,
    val country: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val category: String, // Wallet, Jobs, Studio, Music, Admin
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
