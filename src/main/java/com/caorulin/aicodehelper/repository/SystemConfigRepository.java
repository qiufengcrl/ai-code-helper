package com.caorulin.aicodehelper.repository;

import com.caorulin.aicodehelper.entity.SystemConfig;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 系统配置 Repository
 */
@Repository
public interface SystemConfigRepository extends CrudRepository<SystemConfig, Long> {

    /**
     * 根据配置键查找
     */
    Optional<SystemConfig> findByConfigKey(String configKey);
}
