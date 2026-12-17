package com.codewithmosh.store.mappers;

import com.codewithmosh.store.dtos.RegisterUserDto;
import com.codewithmosh.store.dtos.UpdateUserDto;
import com.codewithmosh.store.dtos.UserChangePasswordDto;
import org.mapstruct.Mapper;
import com.codewithmosh.store.dtos.UserDto;
import com.codewithmosh.store.entities.User;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDot(User user);
    User toEntity(RegisterUserDto dto);
    void update(UpdateUserDto dto, @MappingTarget User user);
}
