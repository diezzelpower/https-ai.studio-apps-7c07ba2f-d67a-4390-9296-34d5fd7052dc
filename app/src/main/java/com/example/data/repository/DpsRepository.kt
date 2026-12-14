package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.SavedRig
import com.example.data.model.ServiceRequest
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class DpsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeSavedRigs(userId: String): Flow<List<SavedRig>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/saved_rigs"
        emitAll(
            db.collection("users").document(uid).collection("saved_rigs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedRig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeServiceRequests(userId: String): Flow<List<ServiceRequest>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/service_requests"
        emitAll(
            db.collection("users").document(uid).collection("service_requests")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ServiceRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ) ?: UserProfile(userId = uid, darkModeEnabled = true)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveRig(rig: SavedRig): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saved_rigs"
        return try {
            val uid = requireUserId()
            val unitLabel = rig.unitLabel.trim().take(60)
            val yearMakeModel = rig.yearMakeModel.trim().take(100)
            require(unitLabel.isNotEmpty()) { "Unit nickname is required." }
            require(yearMakeModel.isNotEmpty()) { "Truck year/make/model is required." }

            val engineOrAxle = rig.engineOrAxle.trim().take(60)
            val plateOrVin = rig.plateOrVin.trim().take(40)
            val tireSize = rig.tireSize.trim().take(30)
            val trailerInfo = rig.trailerInfo.trim().take(80)

            val rigsCol = db.collection("users").document(uid).collection("saved_rigs")
            if (rig.id.isBlank()) {
                val docRef = rigsCol.document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "unitLabel" to unitLabel,
                    "yearMakeModel" to yearMakeModel,
                    "engineOrAxle" to engineOrAxle,
                    "plateOrVin" to plateOrVin,
                    "tireSize" to tireSize,
                    "trailerInfo" to trailerInfo,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                val docRef = rigsCol.document(rig.id)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "unitLabel" to unitLabel,
                        "yearMakeModel" to yearMakeModel,
                        "engineOrAxle" to engineOrAxle,
                        "plateOrVin" to plateOrVin,
                        "tireSize" to tireSize,
                        "trailerInfo" to trailerInfo,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val op = if (rig.id.isBlank()) OperationType.CREATE else OperationType.UPDATE
            handleFirestoreError(e, op, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRig(rigId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saved_rigs/$rigId"
        return try {
            val uid = requireUserId()
            require(rigId.isNotBlank()) { "Rig ID must not be blank for delete." }
            val docRef = db.collection("users").document(uid).collection("saved_rigs").document(rigId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitServiceRequest(request: ServiceRequest): Result<ServiceRequest> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/service_requests"
        return try {
            val uid = requireUserId()
            val driverName = request.driverName.trim().take(80)
            val callbackPhone = request.callbackPhone.trim().take(30)
            val companyName = request.companyName.trim().take(100)
            val vehicleSummary = request.vehicleSummary.trim().take(120)
            val unitOrPlate = request.unitOrPlate.trim().take(60)
            val trailerInfo = request.trailerInfo.trim().take(80)
            val selectedServicesCsv = request.selectedServicesCsv.trim().take(300)
            val coverageTown = request.coverageTown.trim().take(60)
            val highwayLocation = request.highwayLocation.trim().take(160)
            val preferredPayment = request.preferredPayment.trim().take(40)
            val notes = request.notes.trim().take(500)

            require(driverName.isNotEmpty()) { "Driver name is required." }
            require(callbackPhone.isNotEmpty()) { "Callback phone is required." }
            require(vehicleSummary.isNotEmpty()) { "Truck info is required." }
            require(selectedServicesCsv.isNotEmpty()) { "Select at least one service." }
            require(coverageTown.isNotEmpty()) { "Coverage town is required." }
            require(highwayLocation.isNotEmpty()) { "Highway/location is required." }
            require(preferredPayment.isNotEmpty()) { "Preferred payment is required." }

            val ticketCode = request.ticketCode.trim().take(30).ifBlank {
                "DPS-${Random.nextInt(1000, 9999)}"
            }

            val docRef = db.collection("users").document(uid).collection("service_requests").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "ticketCode" to ticketCode,
                "driverName" to driverName,
                "callbackPhone" to callbackPhone,
                "companyName" to companyName,
                "vehicleSummary" to vehicleSummary,
                "unitOrPlate" to unitOrPlate,
                "trailerInfo" to trailerInfo,
                "selectedServicesCsv" to selectedServicesCsv,
                "coverageTown" to coverageTown,
                "highwayLocation" to highwayLocation,
                "trailerLoaded" to request.trailerLoaded,
                "emergencyStop" to request.emergencyStop,
                "preferredPayment" to preferredPayment,
                "notes" to notes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()

            // Persist driver contact defaults for faster future breakdown tickets
            upsertDriverDefaults(
                uid = uid,
                driverName = driverName,
                callbackPhone = callbackPhone,
                companyName = companyName,
            )

            Result.success(
                request.copy(
                    id = docRef.id,
                    userId = uid,
                    ticketCode = ticketCode,
                    driverName = driverName,
                    callbackPhone = callbackPhone,
                    companyName = companyName,
                    vehicleSummary = vehicleSummary,
                    unitOrPlate = unitOrPlate,
                    trailerInfo = trailerInfo,
                    selectedServicesCsv = selectedServicesCsv,
                    coverageTown = coverageTown,
                    highwayLocation = highwayLocation,
                    preferredPayment = preferredPayment,
                    notes = notes,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRequest(requestId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/service_requests/$requestId"
        return try {
            val uid = requireUserId()
            require(requestId.isNotBlank()) { "Request ID must not be blank for delete." }
            val docRef = db.collection("users").document(uid).collection("service_requests").document(requestId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val profileRef = db.collection("users").document(uid)
            docPath = profileRef.path
            val existing = profileRef.get().await()
            if (!existing.exists()) {
                profileRef.set(
                    mapOf(
                        "userId" to uid,
                        "darkModeEnabled" to enabled,
                        "defaultDriverName" to "",
                        "defaultDriverPhone" to "",
                        "defaultCompanyName" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                profileRef.update(
                    mapOf(
                        "darkModeEnabled" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun upsertDriverDefaults(
        uid: String,
        driverName: String,
        callbackPhone: String,
        companyName: String,
    ) {
        val profileRef = db.collection("users").document(uid)
        val existing = profileRef.get().await()
        if (!existing.exists()) {
            profileRef.set(
                mapOf(
                    "userId" to uid,
                    "darkModeEnabled" to true,
                    "defaultDriverName" to driverName,
                    "defaultDriverPhone" to callbackPhone,
                    "defaultCompanyName" to companyName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } else {
            profileRef.update(
                mapOf(
                    "defaultDriverName" to driverName,
                    "defaultDriverPhone" to callbackPhone,
                    "defaultCompanyName" to companyName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }
}
