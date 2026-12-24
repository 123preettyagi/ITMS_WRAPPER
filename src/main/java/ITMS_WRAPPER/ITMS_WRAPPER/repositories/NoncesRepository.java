package ITMS_WRAPPER.ITMS_WRAPPER.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import ITMS_WRAPPER.ITMS_WRAPPER.entity.UsedNonce;

public interface NoncesRepository extends JpaRepository<UsedNonce, Long>
{

}