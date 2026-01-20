package com.north.twitter.social.internal.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface BlockRepository extends JpaRepository<Block, Long> {
    Optional<Block> findByBlockerUsernameAndBlockedUsername(String blockerUsername, String blockedUsername);
    List<Block> findByBlockerUsername(String blockerUsername);
}
