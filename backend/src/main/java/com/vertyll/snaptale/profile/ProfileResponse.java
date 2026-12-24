package com.vertyll.snaptale.profile;

import com.vertyll.snaptale.follow.FollowCounts;
import com.vertyll.snaptale.user.UserProfile;

record ProfileResponse(UserProfile user, FollowCounts follows, long likes, boolean followedByMe) {
}
