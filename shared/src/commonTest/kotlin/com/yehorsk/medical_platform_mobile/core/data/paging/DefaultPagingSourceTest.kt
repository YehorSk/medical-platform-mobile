package com.yehorsk.medical_platform_mobile.core.data.paging

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.PagedResponseDto
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.DataErrorException
import com.yehorsk.medical_platform_mobile.core.util.Result
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class DefaultPagingSourceTest {

    private val pages = listOf(listOf("a", "b"), listOf("b", "c"))

    private val source = DefaultPagingSource<String>(pageSize = 2, itemId = { it }) { page, size ->
        Result.Success(
            PagedResponseDto(content = pages[page], page = page, size = size, hasNext = page < pages.lastIndex)
        )
    }

    private fun refresh() = LoadParams.Refresh<Int>(key = null, loadSize = 2, placeholdersEnabled = false)

    private fun append(page: Int) = LoadParams.Append(key = page, loadSize = 2, placeholdersEnabled = false)

    @Test
    fun firstPagePointsToNextPage() = runBlocking {
        val result = assertIs<LoadResult.Page<Int, String>>(source.load(refresh()))
        assertEquals(listOf("a", "b"), result.data)
        assertEquals(1, result.nextKey)
    }

    @Test
    fun lastPageEndsPagingAndSkipsLoadedItems() = runBlocking {
        source.load(refresh())
        val result = assertIs<LoadResult.Page<Int, String>>(source.load(append(1)))
        assertEquals(listOf("c"), result.data)
        assertNull(result.nextKey)
    }

    @Test
    fun failureIsReturnedAsDataErrorException() = runBlocking {
        val failing = DefaultPagingSource<String>(pageSize = 2, itemId = { it }) { _, _ ->
            Result.Failure(DataError.Remote.Status.SERVER_ERROR)
        }
        val result = assertIs<LoadResult.Error<Int, String>>(failing.load(refresh()))
        assertEquals(DataError.Remote.Status.SERVER_ERROR, assertIs<DataErrorException>(result.throwable).error)
    }
}
