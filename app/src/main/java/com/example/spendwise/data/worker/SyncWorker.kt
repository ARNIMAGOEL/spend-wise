
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.spendwise.data.local.DatabaseProvider
import com.example.spendwise.data.repository.FirestoreRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {

        val userId =
            FirebaseAuth.getInstance()
                .currentUser
                ?.uid
                ?: return Result.success()

        return try {

            val database =
                DatabaseProvider.getDatabase(applicationContext)

            val transactions =
                database.transactionDao()
                    .getAllTransactions(userId)
                    .first()

            val firestoreRepository =
                FirestoreRepository()

            transactions.forEach { transaction ->
                firestoreRepository.uploadTransaction(transaction)
            }

            Result.success()

        } catch (e: Exception) {

            e.printStackTrace()

            Result.retry()
        }
    }
}

