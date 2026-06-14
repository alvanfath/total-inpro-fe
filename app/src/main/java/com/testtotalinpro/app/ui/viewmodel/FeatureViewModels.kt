package com.testtotalinpro.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.testtotalinpro.app.data.NamaGroup
import com.testtotalinpro.app.data.NetworkClient
import com.testtotalinpro.app.data.Transaksi
import com.testtotalinpro.app.data.TransaksiRequest
import com.testtotalinpro.app.data.TreeNode
import com.testtotalinpro.app.data.TreeNodeAll
import com.testtotalinpro.app.data.TreeRequest
import com.testtotalinpro.app.data.UserNama
import com.testtotalinpro.app.data.UserNamaRequest
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class UserNamaViewModel : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _pageSize = MutableStateFlow(10)
    val pageSize: StateFlow<Int> = _pageSize.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _userList = MutableStateFlow<List<UserNama>>(emptyList())
    val userList: StateFlow<List<UserNama>> = _userList.asStateFlow()
    private val _groupedList = MutableStateFlow<List<NamaGroup>>(emptyList())
    val groupedList: StateFlow<List<NamaGroup>> = _groupedList.asStateFlow()

    private val _totalPages = MutableStateFlow(1)
    val totalPages: StateFlow<Int> = _totalPages.asStateFlow()

    private val _totalItems = MutableStateFlow(0)
    val totalItems: StateFlow<Int> = _totalItems.asStateFlow()

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(500)
                .distinctUntilChanged()
                .collect {
                    _currentPage.value = 1
                    fetchData()
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onPageChanged(page: Int) {
        if (_currentPage.value != page) {
            _currentPage.value = page
            fetchData()
        }
    }

    fun onPageSizeChanged(size: Int) {
        if (_pageSize.value != size) {
            _pageSize.value = size
            _currentPage.value = 1
            fetchData()
        }
    }

    fun fetchData() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val service = NetworkClient.getService()
                val query = _searchQuery.value.takeIf { it.isNotEmpty() }
                val response = service.getUserNama(
                    search = query,
                    page = _currentPage.value,
                    size = _pageSize.value
                )
                if (response.success && response.data != null) {
                    _userList.value = response.data
                    val meta = response.meta
                    if (meta != null) {
                        _totalPages.value = meta.lastPage
                        _totalItems.value = meta.total
                    } else {
                        val total = response.total ?: response.data.size
                        _totalItems.value = total
                        _totalPages.value = (total + _pageSize.value - 1) / _pageSize.value
                    }
                } else {
                    _errorMessage.value = response.message ?: "Gagal memuat data user"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Terjadi kesalahan koneksi"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchGroupedName() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val service = NetworkClient.getService()
                val response = service.getGroupName()
                if (response.success && response.data != null) {
                    _groupedList.value = response.data
                } else {
                    _errorMessage.value = response.message ?: "Gagal memuat data nama"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Terjadi kesalahan koneksi"
            } finally {
                _isLoading.value = false
            }
        }
    }

}

@OptIn(FlowPreview::class)
class TransaksiViewModel : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _pageSize = MutableStateFlow(10)
    val pageSize: StateFlow<Int> = _pageSize.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _transaksiList = MutableStateFlow<List<Transaksi>>(emptyList())
    val transaksiList: StateFlow<List<Transaksi>> = _transaksiList.asStateFlow()

    private val _totalPages = MutableStateFlow(1)
    val totalPages: StateFlow<Int> = _totalPages.asStateFlow()

    private val _totalItems = MutableStateFlow(0)
    val totalItems: StateFlow<Int> = _totalItems.asStateFlow()

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(500)
                .distinctUntilChanged()
                .collect {
                    _currentPage.value = 1
                    fetchData()
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onPageChanged(page: Int) {
        if (_currentPage.value != page) {
            _currentPage.value = page
            fetchData()
        }
    }

    fun onPageSizeChanged(size: Int) {
        if (_pageSize.value != size) {
            _pageSize.value = size
            _currentPage.value = 1
            fetchData()
        }
    }

    fun fetchData() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val service = NetworkClient.getService()
                val query = _searchQuery.value.takeIf { it.isNotEmpty() }
                val response = service.getTransaksi(
                    search = query,
                    page = _currentPage.value,
                    size = _pageSize.value
                )
                if (response.success && response.data != null) {
                    _transaksiList.value = response.data
                    val meta = response.meta
                    if (meta != null) {
                        _totalPages.value = meta.lastPage
                        _totalItems.value = meta.total
                    } else {
                        val total = response.total ?: response.data.size
                        _totalItems.value = total
                        _totalPages.value = (total + _pageSize.value - 1) / _pageSize.value
                    }
                } else {
                    _errorMessage.value = response.message ?: "Gagal memuat data transaksi"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Terjadi kesalahan koneksi"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addTransaksi(tanggal: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val service = NetworkClient.getService()
                val response = service.addTransaksi(TransaksiRequest(tanggal))
                if (response.success) {
                    fetchData()
                    onSuccess()
                } else {
                    _errorMessage.value = response.message ?: "Gagal menambah transaksi"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Terjadi kesalahan koneksi"
            } finally {
                _isLoading.value = false
            }
        }
    }
}

@OptIn(FlowPreview::class)
class TreeViewModel : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _treeNodes = MutableStateFlow<List<TreeNode>>(emptyList())
    val treeNodes: StateFlow<List<TreeNode>> = _treeNodes.asStateFlow()

    private val _treePath = MutableStateFlow<List<TreeNodeAll>>(emptyList())
    val treePath: StateFlow<List<TreeNodeAll>> = _treePath.asStateFlow()

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(500)
                .distinctUntilChanged()
                .collect {
                    fetchData()
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun fetchData() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val service = NetworkClient.getService()
                val query = _searchQuery.value
                val response = if (query.isEmpty()) {
                    service.getTree()
                } else {
                    service.searchTree(query)
                }
                if (response.success && response.data != null) {
                    _treeNodes.value = response.data
                } else {
                    _errorMessage.value = response.message ?: "Gagal memuat data tree"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Terjadi kesalahan koneksi"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchDataTree() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val service = NetworkClient.getService()
                val response = service.getAllTree()
                if (response.success && response.data != null) {
                    _treePath.value = response.data
                } else {
                    _errorMessage.value = response.message ?: "Gagal memuat data tree"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Terjadi kesalahan koneksi"
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun addTreeNode(parent: Int?, child: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val service = NetworkClient.getService()
                val response = service.addTreeNode(TreeRequest(parent, child))
                if (response.success) {
                    fetchData()
                    fetchDataTree()
                    onSuccess()
                } else {
                    _errorMessage.value = response.message ?: "Gagal menambah node tree"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Terjadi kesalahan koneksi"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
