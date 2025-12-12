package com.example.evidencia02.Interfaces;

import com.example.evidencia02.User.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface UserApi {

    @GET("api/users")
    Call<List<User>> listarUsuarios();

    @GET("api/users/{id}")
    Call<User> buscarDatos(@Path("id") Long id);

    @POST("api/users")
    Call<User> registrarDatos(@Body User user);

    @PUT("api/users/{id}")
    Call<User> actualizarDatos(@Path("id") Long id, @Body User user);

    @DELETE("api/users/{id}")
    Call<Void> eliminarDatos(@Path("id") Long id);
}