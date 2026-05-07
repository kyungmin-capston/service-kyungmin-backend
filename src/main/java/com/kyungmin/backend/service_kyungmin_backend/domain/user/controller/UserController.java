package com.kyungmin.backend.service_kyungmin_backend.domain.user.controller;

import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.*;
import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.user.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "유저 API")
public class UserController {
    private final UserService userService;

    @PostMapping("/signup")
    @Operation(summary = "회원가입", description = "비밀번호를 해시(BCrypt)로 저장하여 회원가입합니다.")
    public UserDTO signUp(@Valid @RequestBody UserCreateDTO request) {
        return userService.signUp(request);
    }

    @PostMapping("/login")
    @Operation(summary = "로그인", description = "평문 비밀번호와 저장된 해시를 비교하여 로그인합니다.")
    public UserDTO login(@Valid @RequestBody UserLoginDTO request) {
        return userService.login(request);
    }

    @PostMapping("/find-id")
    @Operation(summary = "아이디 찾기", description = "이메일로 가입된 계정의 아이디(userName)를 조회합니다.")
    public UserFindIdResponseDTO findId(@Valid @RequestBody UserFindIdRequestDTO request) {
        return userService.findUserNameByEmail(request);
    }

    @PostMapping("/reset-password")
    @Operation(summary = "비밀번호 재설정", description = "userName + userEmail로 사용자를 조회한 뒤 새 비밀번호를 BCrypt로 저장합니다.")
    public UserDTO resetPassword(@Valid @RequestBody UserResetPasswordDTO request) {
        return userService.resetPassword(request);
    }

    @GetMapping
    @Operation(summary = "유저 목록 조회", description = "조건(userName, userNickname, userEmail, region, regionDetail, searchValue)으로 유저를 조회합니다. 기본값은 limit=10, offset=0 입니다.")
    public UserSearchResultDTO getUsers(
            @Parameter(description = "유저명", example = "test01") @RequestParam(name = "userName", required = false) String userName,
            @Parameter(description = "닉네임", example = "강아지집사") @RequestParam(name = "userNickname", required = false) String userNickname,
            @Parameter(description = "이메일", example = "test@example.com") @RequestParam(name = "userEmail", required = false) String userEmail,
            @Parameter(description = "지역", example = "서울") @RequestParam(name = "region", required = false) String region,
            @Parameter(description = "상세 지역", example = "강남구") @RequestParam(name = "regionDetail", required = false) String regionDetail,
            @Parameter(description = "통합 검색어(userName/userNickname/userEmail)", example = "test") @RequestParam(name = "searchValue", required = false) String searchValue,
            @Parameter(description = "조회 개수", example = "10") @RequestParam(name = "limit", defaultValue = "10") Integer limit,
            @Parameter(description = "조회 시작 위치", example = "0") @RequestParam(name = "offset", defaultValue = "0") Integer offset
    ) {
        UserSearchCriteriaDTO criteria = new UserSearchCriteriaDTO();
        criteria.setUserName(userName);
        criteria.setUserNickname(userNickname);
        criteria.setUserEmail(userEmail);
        criteria.setRegion(region);
        criteria.setRegionDetail(regionDetail);
        criteria.setSearchValue(searchValue);
        criteria.setLimit(limit);
        criteria.setOffset(offset);
        return userService.getUsers(criteria);
    }

    @GetMapping("/{id}")
    @Operation(summary = "유저 단건 조회", description = "유저 ID로 유저를 조회합니다.")
    public UserDTO getUser(
            @Parameter(description = "유저 ID", example = "1") @PathVariable("id") Integer id
    ) {
        return userService.getUserById(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "회원탈퇴", description = "유저를 soft delete 처리합니다.")
    public void deleteUser(
            @Parameter(description = "유저 ID", example = "1") @PathVariable("id") Integer id
    ) {
        userService.deleteUser(id);
    }
    @PatchMapping("/{id}")
    @Operation(summary = "회원 수정", description = "유저 ID로 전달한 필드만 부분 수정합니다. (비밀번호는 BCrypt로 저장)")
    public UserDTO patchUser(
            @Parameter(description = "유저 ID", example = "1") @PathVariable("id") Integer id,
            @Valid @RequestBody UserUpdateDTO updateDTO
    ) {
        return userService.updateUserInfo(id, updateDTO);
    }

}

