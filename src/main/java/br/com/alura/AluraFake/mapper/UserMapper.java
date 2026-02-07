package br.com.alura.AluraFake.mapper;

import br.com.alura.AluraFake.domain.User;
import br.com.alura.AluraFake.dto.user.response.UserResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
}
