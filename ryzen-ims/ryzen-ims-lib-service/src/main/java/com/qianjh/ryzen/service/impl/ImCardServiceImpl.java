package com.qianjh.ryzen.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.qianjh.ryzen.entity.ImCard;
import com.qianjh.ryzen.mapper.ImCardMapper;
import com.qianjh.ryzen.service.ImCardService;
import org.springframework.stereotype.Service;

@Service
public class ImCardServiceImpl extends ServiceImpl<ImCardMapper, ImCard> implements ImCardService {
}
