package com.lucas.goregister.data.repository

import com.lucas.goregister.data.dao.CategoryDao
import com.lucas.goregister.data.model.Category
import com.lucas.goregister.data.remote.FirestoreService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao,
    private val firestoreService: FirestoreService
) {
    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories()

    suspend fun insertCategory(category: Category) {
        val id = categoryDao.insertCategory(category)
        firestoreService.saveCategory(category.copy(id = id))
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
        firestoreService.deleteCategory(category.id)
    }
}

