package com.ader.erp.identity.infrastructure.repository;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
interface SecurityAuditMapper {

  @Insert("""
      insert into log_operation (
        org_id,
        user_id,
        username,
        session_id,
        module_code,
        action_code,
        biz_type,
        biz_id,
        result,
        reason_code,
        client_ip_hash,
        user_agent_hash,
        trace_id,
        cost_ms
      ) values (
        #{orgId},
        #{userId},
        #{username},
        #{sessionId},
        #{moduleCode},
        #{actionCode},
        #{bizType},
        #{bizId},
        #{result},
        #{reasonCode},
        #{clientIpHash},
        #{userAgentHash},
        #{traceId},
        #{costMs}
      )
      """)
  int insertOperationLog(
      @Param("orgId") Long orgId,
      @Param("userId") Long userId,
      @Param("username") String username,
      @Param("sessionId") String sessionId,
      @Param("moduleCode") String moduleCode,
      @Param("actionCode") String actionCode,
      @Param("bizType") String bizType,
      @Param("bizId") Long bizId,
      @Param("result") String result,
      @Param("reasonCode") String reasonCode,
      @Param("clientIpHash") String clientIpHash,
      @Param("userAgentHash") String userAgentHash,
      @Param("traceId") String traceId,
      @Param("costMs") long costMs
  );

  @Insert("""
      insert into aud_change_log (
        org_id,
        biz_type,
        biz_id,
        change_type,
        operator_id,
        trace_id
      ) values (
        #{orgId},
        #{bizType},
        #{bizId},
        #{changeType},
        #{operatorId},
        #{traceId}
      )
      """)
  int insertChangeLog(
      @Param("orgId") Long orgId,
      @Param("bizType") String bizType,
      @Param("bizId") Long bizId,
      @Param("changeType") String changeType,
      @Param("operatorId") Long operatorId,
      @Param("traceId") String traceId
  );
}
