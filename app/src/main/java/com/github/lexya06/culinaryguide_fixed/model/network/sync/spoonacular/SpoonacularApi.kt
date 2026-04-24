package com.github.lexya06.culinaryguide_fixed.model.network.sync.spoonacular

import com.github.lexya06.culinaryguide_fixed.model.network.sync.spoonacular.domain.SpoonacularIngredientSearchResponse
import com.github.lexya06.culinaryguide_fixed.model.network.sync.spoonacular.domain.SpoonacularRecipeSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface SpoonacularApi {

    @GET("recipes/complexSearch")
    suspend fun searchRecipes(
        @Query("query") query: String,
        @Query("addRecipeInformation") addInformation: Boolean = true,
        @Query("fillIngredients") fillIngredients: Boolean = true,
        @Query("addRecipeInstructions") addInstructions: Boolean = true,
        @Query("number") number: Int = 4
    ): SpoonacularRecipeSearchResponse

    @GET("food/ingredients/search")
    suspend fun searchIngredients(
        @Query("query") query: String,
        @Query("metaInformation") metaInformation: Boolean = true,
        @Query("number") number: Int = 5
    ): SpoonacularIngredientSearchResponse
}