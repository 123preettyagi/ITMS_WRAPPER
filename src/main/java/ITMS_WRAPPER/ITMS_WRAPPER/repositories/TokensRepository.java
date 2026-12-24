package ITMS_WRAPPER.ITMS_WRAPPER.repositories;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import ITMS_WRAPPER.ITMS_WRAPPER.entity.AuthToken;

public interface TokensRepository extends JpaRepository<AuthToken, String> {

    @Transactional
    @Modifying
    @Query("UPDATE AuthToken t SET t.consumed = true " +
           "WHERE t.jti = :jti " +
           "AND t.deviceId = :device " +
           "AND t.consumed = false " +
           "AND t.expiresAt > :now")
    int consume(
            @Param("jti") String jti,
            @Param("device") String device,
            @Param("now") Instant now
    );

}