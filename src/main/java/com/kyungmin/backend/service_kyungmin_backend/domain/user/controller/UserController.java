package com.kyungmin.backend.service_kyungmin_backend.domain.user.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserLoginDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserSearchCriteriaDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserSearchResultDTO;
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
}

