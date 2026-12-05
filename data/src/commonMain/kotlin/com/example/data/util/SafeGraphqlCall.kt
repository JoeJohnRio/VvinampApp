package com.example.data.util

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Mutation
import com.apollographql.apollo.api.Query
import com.apollographql.apollo.exception.ApolloGraphQLException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.exception.DefaultApolloException
import com.example.graphql.RegisterMutation

import kotlinx.coroutines.CancellationException

// With no connection there are no GraphQL errors: Apollo puts the reason in `exception` instead.
private fun ApolloResponse<*>.failure(): Exception {
    val errors = errors.orEmpty()
    val cause = exception
    return when {
        errors.isNotEmpty() -> ApolloGraphQLException(errors)
        cause is ApolloNetworkException -> DefaultApolloException("Can't connect. Check your internet and try again.", cause)
        else -> cause ?: DefaultApolloException("The server sent an empty response")
    }
}

suspend fun <D : Mutation.Data, T> ApolloClient.safeMutation(
    mutation: Mutation<D>,
    extract: (D) -> T?
): Result<T> {
    return try {
        val response = this.mutation(mutation).execute()

        when {
            response.hasErrors() || response.data == null -> Result.failure(response.failure())

            else -> {
                val extracted = extract(response.data!!)
                if (extracted != null) {
                    Result.success(extracted)
                } else {
                    Result.failure(DefaultApolloException(message = "Failed to extract data"))
                }
            }
        }
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        Result.failure(e)
    }
}

suspend fun <D : Query.Data, T> ApolloClient.safeQuery(
    query: Query<D>,
    extract: (D) -> T?
): Result<T> {
    return try {
        val response = this.query(query).execute()
        when {
            response.hasErrors() || response.data == null -> Result.failure(response.failure())

            else -> {
                val extracted = extract(response.data!!)
                if (extracted != null) {
                    Result.success(extracted)
                } else {
                    Result.failure(DefaultApolloException(message = "Failed to extract data"))
                }
            }
        }
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        Result.failure(e)
    }
}
