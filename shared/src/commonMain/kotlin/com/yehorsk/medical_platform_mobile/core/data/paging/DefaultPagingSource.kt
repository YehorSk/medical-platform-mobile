package com.yehorsk.medical_platform_mobile.core.data.paging

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.PagedResponseDto
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.DataErrorException
import com.yehorsk.medical_platform_mobile.core.util.Result
import kotlinx.coroutines.flow.Flow

private const val DEFAULT_PAGE_SIZE = 20

class DefaultPagingSource<T : Any>(
    private val pageSize: Int,
    private val itemId: (T) -> Any,
    private val fetchPage: suspend (page: Int, size: Int) -> Result<PagedResponseDto<T>, DataError.Remote>
) : PagingSource<Int, T>() {

    private val loadedIds = mutableSetOf<Any>()

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        val page = params.key ?: 0
        return when (val result = fetchPage(page, pageSize)) {
            is Result.Failure -> LoadResult.Error(DataErrorException(result.error))
            is Result.Success -> LoadResult.Page(
                data = result.data.content.filter { loadedIds.add(itemId(it)) },
                prevKey = null,
                nextKey = if (result.data.hasNext) page + 1 else null
            )
        }
    }

    override fun getRefreshKey(state: PagingState<Int, T>): Int? = null
}

fun <T : Any> pagingFlow(
    itemId: (T) -> Any,
    pageSize: Int = DEFAULT_PAGE_SIZE,
    fetchPage: suspend (page: Int, size: Int) -> Result<PagedResponseDto<T>, DataError.Remote>
): Flow<PagingData<T>> = Pager(
    config = PagingConfig(
        pageSize = pageSize,
        initialLoadSize = pageSize,
        enablePlaceholders = false
    ),
    pagingSourceFactory = { DefaultPagingSource(pageSize, itemId, fetchPage) }
).flow
