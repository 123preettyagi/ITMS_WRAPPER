package ITMS_WRAPPER.ITMS_WRAPPER.repositories;

import java.util.Optional;

import javax.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ITMS_WRAPPER.ITMS_WRAPPER.entity.AppUser;

public interface UsersRepository extends JpaRepository<AppUser, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM AppUser u WHERE u.userId = :id")
    Optional<AppUser> lock(@Param("id") String id);

}