package com.example.demo.controller;

import com.example.demo.dto.UserRequestDto;
import com.example.demo.dto.UserResponseDto;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "API для управления пользователями")
public class RestAPIController {

    private final UserService userService;

    @Operation(summary = "Создать нового пользователя",
            description = "Создаёт пользователя с указанными данными. Email должен быть уникальным.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Пользователь успешно создан",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Неверные данные запроса"),
            @ApiResponse(responseCode = "409", description = "Пользователь с таким email уже существует")
    })
    @PostMapping
    public ResponseEntity<EntityModel<UserResponseDto>> createUser(@Valid @RequestBody UserRequestDto dto) {
        UserResponseDto created = userService.createUser(dto);

        EntityModel<UserResponseDto> userModel = EntityModel.of(created,
                linkTo(methodOn(RestAPIController.class).getUserById(created.getId())).withSelfRel(),
                linkTo(methodOn(RestAPIController.class).getAllUsers()).withRel("all-users"),
                linkTo(methodOn(RestAPIController.class).updateUser(created.getId(), null)).withRel("update"),
                linkTo(methodOn(RestAPIController.class).deleteUser(created.getId())).withRel("delete")
        );

        return new ResponseEntity<>(userModel, HttpStatus.CREATED);
    }

    @Operation(summary = "Получить пользователя по ID",
            description = "Возвращает информацию о пользователе с указанным идентификатором")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь найден",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponseDto>> getUserById(
            @Parameter(description = "ID пользователя", example = "1") @PathVariable Long id) {
        try {
            UserResponseDto user = userService.getUserById(id);

            EntityModel<UserResponseDto> userModel = EntityModel.of(user,
                    linkTo(methodOn(RestAPIController.class).getUserById(id)).withSelfRel(),
                    linkTo(methodOn(RestAPIController.class).getAllUsers()).withRel("all-users"),
                    linkTo(methodOn(RestAPIController.class).updateUser(id, null)).withRel("update"),
                    linkTo(methodOn(RestAPIController.class).deleteUser(id)).withRel("delete")
            );

            return ResponseEntity.ok(userModel);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Получить всех пользователей",
            description = "Возвращает список всех зарегистрированных пользователей")
    @ApiResponse(responseCode = "200", description = "Список пользователей успешно получен")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<UserResponseDto>>> getAllUsers() {
        List<EntityModel<UserResponseDto>> users = userService.getAllUsers().stream()
                .map(user -> EntityModel.of(user,
                        linkTo(methodOn(RestAPIController.class).getUserById(user.getId())).withSelfRel(),
                        linkTo(methodOn(RestAPIController.class).updateUser(user.getId(), null)).withRel("update"),
                        linkTo(methodOn(RestAPIController.class).deleteUser(user.getId())).withRel("delete")
                ))
                .collect(Collectors.toList());

        CollectionModel<EntityModel<UserResponseDto>> collectionModel = CollectionModel.of(users,
                linkTo(methodOn(RestAPIController.class).getAllUsers()).withSelfRel(),
                linkTo(methodOn(RestAPIController.class).createUser(null)).withRel("create")
        );

        return ResponseEntity.ok(collectionModel);
    }

    @Operation(summary = "Обновить пользователя",
            description = "Обновляет данные существующего пользователя по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь успешно обновлён",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Неверные данные запроса"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
            @ApiResponse(responseCode = "409", description = "Email уже используется другим пользователем")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponseDto>> updateUser(
            @Parameter(description = "ID пользователя", example = "1") @PathVariable Long id,
            @Valid @RequestBody UserRequestDto dto) {
        UserResponseDto updated = userService.updateUser(id, dto);

        EntityModel<UserResponseDto> userModel = EntityModel.of(updated,
                linkTo(methodOn(RestAPIController.class).getUserById(id)).withSelfRel(),
                linkTo(methodOn(RestAPIController.class).getAllUsers()).withRel("all-users"),
                linkTo(methodOn(RestAPIController.class).updateUser(id, null)).withRel("update"),
                linkTo(methodOn(RestAPIController.class).deleteUser(id)).withRel("delete")
        );

        return ResponseEntity.ok(userModel);
    }

    @Operation(summary = "Удалить пользователя",
            description = "Удаляет пользователя с указанным ID из системы")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Пользователь успешно удалён"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID пользователя", example = "1") @PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}