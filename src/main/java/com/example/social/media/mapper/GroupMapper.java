package com.example.social.media.mapper;


import com.example.social.media.fileManipulation.FileStorageService;
import com.example.social.media.model.Group;
import com.example.social.media.model.User;
import com.example.social.media.request.GroupCreationRequest;
import com.example.social.media.response.GroupResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class GroupMapper {
    private final FileStorageService fileStorageService;

    public Group toGroup(GroupCreationRequest groupRequest, User user) {
        Group build = Group.builder()
                .name(groupRequest.getName())
                .description(groupRequest.getDescription())
                .groupType(groupRequest.getGroupType())
                .joinPolicy(groupRequest.getJoinPolicy())
                .postPolicy(groupRequest.getPostPolicy())
                .createdBy(user)
                .build();
        if (groupRequest.getImage()!=null){
            String image = fileStorageService.storeFile(groupRequest.getImage());
            build.setImage("/uploads/" + image);
        }
        return build;
    }
    public GroupResponse toGroupResponse(Group group) {
        GroupResponse build = GroupResponse.builder()
                .id(group.getId())
                .name(group.getName())
                .image(group.getImage())
                .description(group.getDescription())
                .groupType(group.getGroupType())
                .joinPolicy(group.getJoinPolicy())
                .postPolicy(group.getPostPolicy())
                .createdAt(group.getCreatedAt())
                .build();
        if (group.getImage() == null){
            build.setImage("");
        }
        return build;
    }
}
