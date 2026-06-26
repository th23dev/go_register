package com.example.myapplication.ui.viewmodel

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.SaleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val saleRepository: SaleRepository
) : ViewModel() {

    fun generateSalesReportPdf(
        outputStream: OutputStream,
        startTime: Long,
        endTime: Long,
        reportTitle: String,
        onComplete: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val sales = saleRepository.getSalesInRangeWithProducts(startTime, endTime)
                
                withContext(Dispatchers.IO) {
                    val pdfDocument = PdfDocument()
                    val paint = Paint()
                    val titlePaint = Paint().apply {
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textSize = 18f
                    }
                    val headerPaint = Paint().apply {
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textSize = 12f
                    }
                    val textPaint = Paint().apply {
                        textSize = 10f
                    }

                    var pageNumber = 1
                    var myPageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
                    var myPage = pdfDocument.startPage(myPageInfo)
                    var canvas = myPage.canvas

                    var yPos = 40f
                    canvas.drawText(reportTitle, 40f, yPos, titlePaint)
                    yPos += 30f

                    canvas.drawText("Data: " + SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()), 40f, yPos, textPaint)
                    yPos += 30f

                    // Headers
                    canvas.drawText("ID", 40f, yPos, headerPaint)
                    canvas.drawText("Data", 80f, yPos, headerPaint)
                    canvas.drawText("Produtos", 180f, yPos, headerPaint)
                    canvas.drawText("Valor", 480f, yPos, headerPaint)
                    yPos += 20f
                    canvas.drawLine(40f, yPos - 15f, 555f, yPos - 15f, paint)

                    val sdf = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault())
                    var totalAmount = 0.0

                    sales.forEach { item ->
                        val sale = item.sale
                        if (sale.isCancelled) return@forEach
                        
                        if (yPos > 800) {
                            pdfDocument.finishPage(myPage)
                            pageNumber++
                            myPageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
                            myPage = pdfDocument.startPage(myPageInfo)
                            canvas = myPage.canvas
                            yPos = 40f
                        }

                        canvas.drawText("#${sale.id}", 40f, yPos, textPaint)
                        canvas.drawText(sdf.format(Date(sale.timestamp)), 80f, yPos, textPaint)
                        
                        val products = item.productNames ?: "N/A"
                        val productLines = products.chunked(45)
                        productLines.forEachIndexed { index, line ->
                            canvas.drawText(line, 180f, yPos, textPaint)
                            if (index < productLines.size - 1) {
                                yPos += 15f
                                if (yPos > 800) {
                                    pdfDocument.finishPage(myPage)
                                    pageNumber++
                                    myPageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
                                    myPage = pdfDocument.startPage(myPageInfo)
                                    canvas = myPage.canvas
                                    yPos = 40f
                                }
                            }
                        }

                        canvas.drawText("R$ %.2f".format(sale.finalAmount), 480f, yPos, textPaint)
                        
                        totalAmount += sale.finalAmount
                        yPos += 20f
                    }

                    yPos += 10f
                    canvas.drawLine(40f, yPos - 15f, 555f, yPos - 15f, paint)
                    canvas.drawText("TOTAL GERAL:", 380f, yPos, headerPaint)
                    canvas.drawText("R$ %.2f".format(totalAmount), 480f, yPos, headerPaint)

                    pdfDocument.finishPage(myPage)
                    pdfDocument.writeTo(outputStream)
                    pdfDocument.close()
                    outputStream.close()
                }
                onComplete()
            } catch (e: Exception) {
                onError(e.message ?: "Erro ao gerar PDF")
            }
        }
    }
}
