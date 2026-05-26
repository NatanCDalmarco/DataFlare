package com.dataflare.identity.api;

public record UserDetailResponse(UserSummaryResponse user) {
public static UserDetailResponse from(UserSummaryResponse user) {
return new UserDetailResponse(user);
}
}
