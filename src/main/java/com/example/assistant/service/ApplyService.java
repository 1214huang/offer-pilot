package com.example.assistant.service;

import com.example.assistant.dto.ApplyItem;
import com.example.assistant.dto.ApplyRequest;
import com.example.assistant.dto.ApplyStats;

import java.util.List;

/**
 * 投递记录业务接口：增删改查 + 统计。
 */
public interface ApplyService {

    /** 新增一条投递记录 */
    ApplyItem create(Long userId, ApplyRequest request);

    /** 查询投递列表，status 为空时查全部，keyword 可搜公司/岗位/备注 */
    List<ApplyItem> list(Long userId, Integer status, String keyword);

    /** 修改投递记录，只能改自己的 */
    ApplyItem update(Long userId, Long id, ApplyRequest request);

    /** 删除投递记录，只能删自己的 */
    void delete(Long userId, Long id);

    /** 统计投递状态和推进率 */
    ApplyStats stats(Long userId);
}
