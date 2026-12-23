package com.example.sikobar.data.remote

import com.example.sikobar.data.TokenProvider
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

/** Semua endpoint StokWarung API (22 endpoint). */
interface ApiService {
    @POST("register")
    suspend fun register(@Body body: RegisterBody): ApiResponse<SessionDto>

    @POST("login")
    suspend fun login(@Body body: LoginBody): ApiResponse<SessionDto>

    @POST("logout")
    suspend fun logout(): ApiResponse<Any>

    @GET("profil")
    suspend fun profile(): ApiResponse<UserDto>

    @PUT("profil")
    suspend fun updateProfile(@Body body: ProfileBody): ApiResponse<UserDto>

    @PUT("profil/password")
    suspend fun updatePassword(@Body body: PasswordBody): ApiResponse<Any>

    @GET("dashboard")
    suspend fun dashboard(): ApiResponse<DashboardDto>

    @GET("produk")
    suspend fun products(): ApiResponse<List<ProductDto>>

    @GET("produk/{id}")
    suspend fun product(@Path("id") id: Int): ApiResponse<ProductDto>

    @Multipart
    @POST("produk")
    suspend fun createProduct(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part?
    ): ApiResponse<ProductDto>

    /** PHP tidak membaca multipart pada PUT, jadi dikirim sebagai POST dengan kolom _method=PUT. */
    @Multipart
    @POST("produk/{id}")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part?
    ): ApiResponse<ProductDto>

    @DELETE("produk/{id}")
    suspend fun deleteProduct(@Path("id") id: Int): ApiResponse<Any>

    @GET("kategori")
    suspend fun categories(): ApiResponse<List<CategoryDto>>

    @POST("kategori")
    suspend fun createCategory(@Body body: CategoryBody): ApiResponse<CategoryDto>

    @PUT("kategori/{id}")
    suspend fun updateCategory(@Path("id") id: Int, @Body body: CategoryBody): ApiResponse<CategoryDto>

    @DELETE("kategori/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): ApiResponse<Any>

    @GET("transaksi")
    suspend fun stockHistory(@Query("produk_id") productId: Int? = null): ApiResponse<List<StockDto>>

    @POST("transaksi")
    suspend fun recordStock(@Body body: StockBody): ApiResponse<StockDto>

    @GET("kasir")
    suspend fun cashiers(): ApiResponse<List<UserDto>>

    @POST("kasir")
    suspend fun createCashier(@Body body: CashierBody): ApiResponse<UserDto>

    @DELETE("kasir/{id}")
    suspend fun deactivateCashier(@Path("id") id: Int): ApiResponse<UserDto>

    @PUT("kasir/{id}/aktifkan")
    suspend fun activateCashier(@Path("id") id: Int): ApiResponse<UserDto>
}

/** Menambahkan token ke setiap permintaan dan mengakhiri sesi jika token ditolak. */
class AuthInterceptor(private val tokens: TokenProvider) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokens.token
        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .apply { if (token != null) header("Authorization", "Bearer $token") }
            .build()
        val response = chain.proceed(request)
        if (response.code == 401 && token != null) tokens.expire(token)
        return response
    }
}

fun createApiService(baseUrl: String, tokens: TokenProvider): ApiService =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(OkHttpClient.Builder().addInterceptor(AuthInterceptor(tokens)).build())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
