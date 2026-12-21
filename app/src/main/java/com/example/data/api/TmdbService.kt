package com.jbuilds.bingemode.data.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbService {
    @GET("search/tv")
    suspend fun searchTv(
        @Query("api_key") apiKey: String,
        @Query("query") query: String
    ): TmdbSearchResponse

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("api_key") apiKey: String,
        @Query("query") query: String
    ): TmdbSearchMultiResponse

    @GET("tv/{tv_id}")
    suspend fun getTvDetails(
        @Path("tv_id") tvId: Int,
        @Query("api_key") apiKey: String
    ): TmdbTvDetails

    @GET("tv/{tv_id}/season/{season_number}")
    suspend fun getSeasonDetails(
        @Path("tv_id") tvId: Int,
        @Path("season_number") seasonNumber: Int,
        @Query("api_key") apiKey: String
    ): TmdbSeasonDetailsResponse

    @GET("trending/tv/week")
    suspend fun getTrendingTv(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int
    ): TmdbTrendingTvResponse

    @GET("trending/movie/week")
    suspend fun getTrendingMovies(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int
    ): TmdbTrendingMovieResponse

    @GET("movie/{movie_id}/images")
    suspend fun getMovieImages(@Path("movie_id") movieId: Int, @Query("api_key") apiKey: String): TmdbImagesResponse

    @GET("tv/{series_id}/images")
    suspend fun getTvImages(@Path("series_id") seriesId: Int, @Query("api_key") apiKey: String): TmdbImagesResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("append_to_response") appendToResponse: String = "release_dates"
    ): TmdbMovieDetails

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int,
        @Query("region") region: String? = null
    ): TmdbTrendingMovieResponse

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int
    ): TmdbTrendingMovieResponse

    @GET("tv/top_rated")
    suspend fun getTopRatedTv(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int
    ): TmdbTrendingTvResponse

    @GET("tv/popular")
    suspend fun getPopularTv(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int
    ): TmdbTrendingTvResponse

    @GET("discover/movie")
    suspend fun discoverLatestMovies(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int,
        @Query("primary_release_date.lte") throughDate: String,
        @Query("sort_by") sortBy: String = "primary_release_date.desc"
    ): TmdbDiscoverResponse

    @GET("discover/tv")
    suspend fun discoverLatestTv(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int,
        @Query("first_air_date.lte") throughDate: String,
        @Query("sort_by") sortBy: String = "first_air_date.desc"
    ): TmdbDiscoverResponse

    @GET("discover/movie")
    suspend fun discoverMoviesByGenre(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): TmdbDiscoverResponse

    @GET("discover/tv")
    suspend fun discoverTvByGenre(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): TmdbDiscoverResponse

    @GET("search/keyword")
    suspend fun searchKeyword(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("page") page: Int = 1
    ): TmdbKeywordSearchResponse

    @GET("discover/tv")
    suspend fun discoverTvByKeyword(
        @Query("api_key") apiKey: String,
        @Query("with_keywords") keywordIds: String,
        @Query("page") page: Int,
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): TmdbDiscoverResponse
}
