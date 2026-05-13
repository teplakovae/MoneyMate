package com.lenolium.kidfinanceapp.data.remote

import com.lenolium.kidfinanceapp.data.model.BoxesResponse
import com.lenolium.kidfinanceapp.data.model.RecentTransactionsResponse
import com.lenolium.kidfinanceapp.data.model.RegisterChildRequest
import com.lenolium.kidfinanceapp.data.model.RegisterChildResponse
import com.lenolium.kidfinanceapp.data.model.RegisterParentRequest
import com.lenolium.kidfinanceapp.data.model.RegisterParentResponse
import com.lenolium.kidfinanceapp.data.model.ConnectChildRequest
import com.lenolium.kidfinanceapp.data.model.ConnectChildResponse
import com.lenolium.kidfinanceapp.data.model.ParentChildrenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("api/children/register")
    suspend fun registerChild(
        @Body request: RegisterChildRequest
    ): Response<RegisterChildResponse>

    @GET("api/children/{id}/boxes")
    suspend fun getBoxesByChildId(
        @Path("id") childId: Int
    ): Response<BoxesResponse>

    @GET("api/children/{id}/recent-transactions")
    suspend fun getRecentTransactionsByChildId(
        @Path("id") childId: Int
    ): Response<RecentTransactionsResponse>

    @POST("api/boxes")
    suspend fun createBox(
        @Body request: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @POST("api/transactions/income")
    suspend fun addIncome(
        @Body request: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @POST("api/transactions/expense")
    suspend fun addExpense(
        @Body request: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @DELETE("api/boxes/{id}")
    suspend fun deleteBox(
        @Path("id") boxId: Int
    ): Response<Unit>

    @GET("api/children/{id}/all-transactions")
    suspend fun getAllTransactionsByChildId(
        @Path("id") childId: Int
    ): Response<RecentTransactionsResponse>

    @POST("api/parents/register")
    suspend fun registerParent(
        @Body request: RegisterParentRequest
    ): Response<RegisterParentResponse>

    @POST("api/parents/connect-child")
    suspend fun connectChildToParent(
        @Body request: ConnectChildRequest
    ): Response<ConnectChildResponse>

    @GET("api/parents/{parentId}/children")
    suspend fun getChildrenByParentId(
        @Path("parentId") parentId: Int
    ): Response<ParentChildrenResponse>
}