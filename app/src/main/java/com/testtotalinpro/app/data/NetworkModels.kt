package com.testtotalinpro.app.data

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: T?,
    @SerializedName("total") val total: Int? = null,
    @SerializedName("meta") val meta: MetaData? = null,
    @SerializedName("message") val message: String? = null
)

data class MetaData(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("last_page") val lastPage: Int,
    @SerializedName("per_page") val perPage: Int,
    @SerializedName("total") val total: Int
)


data class UserNama(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

data class NamaGroup(
    @SerializedName("group")
    val group: String,

    @SerializedName("children")
    val children: List<UserNama>
)

data class Transaksi(
    @SerializedName("id") val id: Int,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("no_transaksi") val noTransaksi: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

data class TreeNode(
    @SerializedName("id") val id: Int,
    @SerializedName("parent_id") val parentId: Int?,
    @SerializedName("name") val name: String,
    @SerializedName("full_path") val fullPath: String,
)

data class TreeNodeAll(
    @SerializedName("id") val id: Int,
    @SerializedName("parent_id") val parentId: Int?,
    @SerializedName("name") val name: String,
    @SerializedName("full_path") val fullPath: String,
    @SerializedName("children_recursive") val children: List<TreeNodeAll> = emptyList(),
)
