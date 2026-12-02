package com.movieanalyser.controller;

import com.movieanalyser.dto.CreateUserRequest;
import com.movieanalyser.dto.PageResponse;
import com.movieanalyser.dto.UserResponse;
import com.movieanalyser.entity.User;
import com.movieanalyser.mapper.PageMapper;
import com.movieanalyser.mapper.UserMapper;
import com.movieanalyser.service.UserService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;

/**
 * Kullanıcı uç noktaları: {@code /api/users}. Kurallar serviste; burada yalnızca
 * istek/yanıt dönüşümü yapılır. Parola hash'i yanıta konmaz.
 */
@Path("/users")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    private UserService users;

    @Inject
    public UserResource(UserService users) {
        this.users = users;
    }

    /** CDI'nin bu bean için proxy oluşturabilmesi için gerekli. */
    protected UserResource() {
        // doğrudan kullanılmaz
    }

    /**
     * Kayıt. Başarılı olursa 201 döner. {@code Location} kayıt yolunu değil,
     * yeni kullanıcının adresini gösterir: {@code /api/users/{id}}.
     */
    @POST
    @Path("/register")
    public Response register(@Valid @NotNull CreateUserRequest request, @Context UriInfo uriInfo) {
        User user = users.register(request.username(), request.email(), request.password());
        URI location = uriInfo.getBaseUriBuilder().path("users").path(String.valueOf(user.getId())).build();
        return Response.created(location).entity(UserMapper.toResponse(user)).build();
    }

    /** {@code ?page=} varsayılan 1, {@code ?size=} varsayılan 20. Sıra kullanıcı adıdır. */
    @GET
    public PageResponse<UserResponse> list(@QueryParam("page") String page, @QueryParam("size") String size) {
        return PageMapper.toResponse(
                users.listUsers(QueryParams.page(page), QueryParams.size(size)),
                UserMapper::toResponse);
    }

    @GET
    @Path("/{id}")
    public UserResponse get(@PathParam("id") String id) {
        return UserMapper.toResponse(users.getUser(id));
    }
}
