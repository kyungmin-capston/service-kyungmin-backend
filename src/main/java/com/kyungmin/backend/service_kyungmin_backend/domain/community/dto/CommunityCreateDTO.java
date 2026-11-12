package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import com.kyungmin.backend.service_kyungmin_backend.domain.image.ImageCrop;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CommunityCreateDTO {
    @NotBlank(message = "communityName은 필수입니다.")
    private String communityName;

    @NotNull(message = "regionId는 필수입니다.")
    private Integer regionId;
    
    private Integer regionDetailId;
    @NotBlank(message = "simpleIntroduce는 필수입니다.")
    @Size(max = 50, message = "simpleIntroduce는 50자 이하여야 합니다.")
    private String simpleIntroduce;

    @NotBlank(message = "introduce는 필수입니다.")
    private String introduce;

    private Integer userId; // 커뮤니티 생성자 ID 시큐리티 들어가면 로그인한 유저의 ID로 설정

    private String imageUrl;
    private ImageCrop imageCrop;
}
