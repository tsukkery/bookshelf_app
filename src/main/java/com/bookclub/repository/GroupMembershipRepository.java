package com.bookclub.repository;

import com.bookclub.entity.GroupMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface GroupMembershipRepository extends JpaRepository<GroupMembership, Long> {
    @Modifying
    @Query("delete from GroupMembership t where t.id = ?1")
    void delete(Long entityId);
}
