package com.github.lexya06.culinaryguide_fixed.model.database.module

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.github.lexya06.culinaryguide_fixed.model.database.dao.CookingStepDao
import com.github.lexya06.culinaryguide_fixed.model.database.dao.IngredientDao
import com.github.lexya06.culinaryguide_fixed.model.database.dao.RecipeDao
import com.github.lexya06.culinaryguide_fixed.model.database.dao.RecipeIngredientXRefDao
import com.github.lexya06.culinaryguide_fixed.model.database.entity.CookingStep
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Ingredient
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Recipe
import com.github.lexya06.culinaryguide_fixed.model.database.entity.RecipeIngredientXRef
import com.github.lexya06.culinaryguide_fixed.model.database.entity.converter.SyncStatusConverter

@Database(
    entities = [Recipe::class, Ingredient::class, CookingStep::class, RecipeIngredientXRef::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(SyncStatusConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun ingredientDao(): IngredientDao
    abstract fun cookingStepDao(): CookingStepDao
    abstract fun recipeIngredientXRefDao(): RecipeIngredientXRefDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "culinary_guide.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}