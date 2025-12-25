package aston.lab.currentaccount.service.impl;

import aston.lab.currentaccount.data.repository.ClosureReasonRepository;
import aston.lab.currentaccount.dto.ClosureReasonDto;
import aston.lab.currentaccount.service.ClosureReasonService;
import aston.lab.currentaccount.service.mapper.ClosureReasonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClosureReasonServiceImpl implements ClosureReasonService {

    private final ClosureReasonRepository closureReasonRepository;
    private final ClosureReasonMapper closureReasonMapper;

    @Override
    @Cacheable("DictionaryClosureReason")
    public List<ClosureReasonDto> getAllClosureReason() {
        return closureReasonRepository.findAll().stream()
                .map(closureReasonMapper::toClosureReasonDto)
                .collect(Collectors.toList());
    }

    @Scheduled(cron = "0 0 9 * * *")
    @CacheEvict(value = "DictionaryClosureReason", allEntries = true)
    public void evictClosureInfoCache(){
        log.info("Кэш DictionaryClosureReason очищен по расписанию");
    }

}