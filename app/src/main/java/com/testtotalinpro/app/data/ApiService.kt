package com.testtotalinpro.app.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class TransaksiRequest(
    @SerializedName("tanggal") val tanggal: String
)

data class TreeRequest(
    @SerializedName("parent_id") val parent: Int?,
    @SerializedName("child") val child: String
)

data class UserNamaRequest(
    @SerializedName("nama") val nama: String
)

interface ApiService {
    // Fitur 1: User Nama
    @GET("api/user/nama")
    suspend fun getUserNama(
        @Query("search") search: String? = null,
        @Query("page") page: Int? = null,
        @Query("size") size: Int? = null
    ): ApiResponse<List<UserNama>>

    @GET("api/user/grouping-nama")
    suspend fun getGroupName(): ApiResponse<List<NamaGroup>>

    @POST("api/user/nama")
    suspend fun addUserNama(
        @Body body: UserNamaRequest
    ): ApiResponse<UserNama>

    // Fitur 2: Transaksi
    @GET("api/user/transaksi")
    suspend fun getTransaksi(
        @Query("search") search: String? = null,
        @Query("page") page: Int? = null,
        @Query("size") size: Int? = null
    ): ApiResponse<List<Transaksi>>

    @POST("api/user/transaksi")
    suspend fun addTransaksi(
        @Body body: TransaksiRequest
    ): ApiResponse<Transaksi>

    // Fitur 3: Tree
    @GET("api/user/tree")
    suspend fun getTree(): ApiResponse<List<TreeNode>>

    @GET("api/user/tree/search")
    suspend fun searchTree(
        @Query("full_path") fullPath: String
    ): ApiResponse<List<TreeNode>>

    @POST("api/user/tree/store")
    suspend fun addTreeNode(
        @Body body: TreeRequest
    ): ApiResponse<TreeNode>

    @GET("api/user/tree/all")
    suspend fun getAllTree(): ApiResponse<List<TreeNodeAll>>

}
