package ITMS_WRAPPER.ITMS_WRAPPER.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ITMS_WRAPPER.ITMS_WRAPPER.entity.AppDevice;

public interface DevicesRepository extends JpaRepository<AppDevice, String> 
{

    Optional<AppDevice> findByActiveUserId(String userId);

}