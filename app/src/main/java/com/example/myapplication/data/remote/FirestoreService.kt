package com.example.myapplication.data.remote

import com.example.myapplication.data.model.CashRegister
import com.example.myapplication.data.model.Category
import com.example.myapplication.data.model.FinancialEntry
import com.example.myapplication.data.model.FinancialExit
import com.example.myapplication.data.model.Product
import com.example.myapplication.data.model.Sale
import com.example.myapplication.data.model.SaleItem
import com.example.myapplication.data.model.Supplier
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreService @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val productsCollection = firestore.collection("products")
    private val salesCollection = firestore.collection("sales")
    private val categoriesCollection = firestore.collection("categories")
    private val suppliersCollection = firestore.collection("suppliers")
    private val registersCollection = firestore.collection("cash_registers")
    private val entriesCollection = firestore.collection("financial_entries")
    private val exitsCollection = firestore.collection("financial_exits")

    // Real-time Flows
    fun observeProducts(): Flow<List<Product>> = productsCollection.snapshots().map { it.toObjects(Product::class.java) }
    fun observeSales(): Flow<List<FirestoreSale>> = salesCollection.snapshots().map { it.toObjects(FirestoreSale::class.java) }
    fun observeCategories(): Flow<List<Category>> = categoriesCollection.snapshots().map { it.toObjects(Category::class.java) }
    fun observeSuppliers(): Flow<List<Supplier>> = suppliersCollection.snapshots().map { it.toObjects(Supplier::class.java) }
    fun observeRegisters(): Flow<List<CashRegister>> = registersCollection.snapshots().map { it.toObjects(CashRegister::class.java) }
    fun observeEntries(): Flow<List<FinancialEntry>> = entriesCollection.snapshots().map { it.toObjects(FinancialEntry::class.java) }
    fun observeExits(): Flow<List<FinancialExit>> = exitsCollection.snapshots().map { it.toObjects(FinancialExit::class.java) }

    suspend fun saveProduct(product: Product) {
        productsCollection.document(product.id.toString()).set(product).await()
    }

    suspend fun deleteProduct(productId: Long) {
        productsCollection.document(productId.toString()).delete().await()
    }

    suspend fun getAllProducts(): List<Product> {
        return productsCollection.get().await().toObjects(Product::class.java)
    }

    suspend fun saveSale(sale: Sale, items: List<SaleItem>) {
        val saleData = mapOf(
            "sale" to sale,
            "items" to items
        )
        salesCollection.document(sale.id.toString()).set(saleData).await()
    }

    suspend fun updateSaleStatus(saleId: Long, isCancelled: Boolean) {
        salesCollection.document(saleId.toString()).update("sale.isCancelled", isCancelled).await()
    }

    suspend fun saveCategory(category: Category) {
        categoriesCollection.document(category.id.toString()).set(category).await()
    }

    suspend fun deleteCategory(categoryId: Long) {
        categoriesCollection.document(categoryId.toString()).delete().await()
    }

    suspend fun getAllCategories(): List<Category> {
        return categoriesCollection.get().await().toObjects(Category::class.java)
    }

    suspend fun saveSupplier(supplier: Supplier) {
        suppliersCollection.document(supplier.id.toString()).set(supplier).await()
    }

    suspend fun deleteSupplier(supplierId: Long) {
        suppliersCollection.document(supplierId.toString()).delete().await()
    }

    suspend fun getAllSuppliers(): List<Supplier> {
        return suppliersCollection.get().await().toObjects(Supplier::class.java)
    }

    suspend fun saveRegister(register: CashRegister) {
        registersCollection.document(register.id.toString()).set(register).await()
    }

    suspend fun saveEntry(entry: FinancialEntry) {
        entriesCollection.document(entry.id.toString()).set(entry).await()
    }

    suspend fun saveExit(exit: FinancialExit) {
        exitsCollection.document(exit.id.toString()).set(exit).await()
    }

    suspend fun updateEntryStatus(entryId: Long, isCancelled: Boolean) {
        entriesCollection.document(entryId.toString()).update("isCancelled", isCancelled).await()
    }

    suspend fun updateExitStatus(exitId: Long, isCancelled: Boolean) {
        exitsCollection.document(exitId.toString()).update("isCancelled", isCancelled).await()
    }

    suspend fun getAllRegisters(): List<CashRegister> = registersCollection.get().await().toObjects(CashRegister::class.java)
    suspend fun getAllEntries(): List<FinancialEntry> = entriesCollection.get().await().toObjects(FinancialEntry::class.java)
    suspend fun getAllExits(): List<FinancialExit> = exitsCollection.get().await().toObjects(FinancialExit::class.java)

    suspend fun getAllSales(): List<FirestoreSale> = salesCollection.get().await().toObjects(FirestoreSale::class.java)
}

data class FirestoreSale(
    val sale: Sale = Sale(),
    val items: List<SaleItem> = emptyList()
)
