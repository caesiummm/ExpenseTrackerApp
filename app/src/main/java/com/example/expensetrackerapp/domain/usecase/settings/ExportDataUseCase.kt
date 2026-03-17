package com.example.expensetrackerapp.domain.usecase.settings

import android.content.Context
import android.os.Environment
import com.example.expensetrackerapp.data.repository.CategoryRepository
import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.domain.model.ExportFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.format.DateTimeFormatter

class ExportDataUseCase(
    private val expenseRepo: ExpenseEntryRepository,
    private val categoryRepo: CategoryRepository
) {
    suspend operator fun invoke(context: Context, format: ExportFormat): File {
        val expenses = expenseRepo.observeAllRegular().first()
        val categories = categoryRepo.observeAll().first()
        val categoryMap = categories.associateBy { it.id }
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE

        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val timestamp = System.currentTimeMillis()

        return withContext(Dispatchers.IO) {
            when (format) {
            ExportFormat.CSV -> {
                val file = File(downloadsDir, "expenses_$timestamp.csv")
                val sb = StringBuilder()
                sb.appendLine("id,amount,currency,date,description,category")
                expenses.forEach { e ->
                    val categoryName = e.categoryId?.let { categoryMap[it]?.name } ?: ""
                    sb.appendLine("${e.id},${e.amount},${e.currency},${formatter.format(e.date)},\"${e.description.replace("\"", "\"\"")}\",\"$categoryName\"")
                }
                file.writeText(sb.toString())
                file
            }
            ExportFormat.JSON -> {
                val file = File(downloadsDir, "expenses_$timestamp.json")
                val array = JSONArray()
                expenses.forEach { e ->
                    val obj = JSONObject()
                    obj.put("id", e.id)
                    obj.put("amount", e.amount)
                    obj.put("currency", e.currency)
                    obj.put("date", formatter.format(e.date))
                    obj.put("description", e.description)
                    obj.put("category", e.categoryId?.let { categoryMap[it]?.name } ?: "")
                    array.put(obj)
                }
                file.writeText(array.toString(2))
                file
            }
            }
        }
    }
}
