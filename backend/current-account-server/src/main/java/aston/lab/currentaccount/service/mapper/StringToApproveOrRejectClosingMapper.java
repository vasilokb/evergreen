package aston.lab.currentaccount.service.mapper;

import aston.lab.currentaccount.dto.ApproveOrRejectClosing;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToApproveOrRejectClosingMapper
        implements Converter<String, ApproveOrRejectClosing> {

    @Override
    public ApproveOrRejectClosing convert(String source) {
        if (source.isBlank()) {
            return null;
        }
        return ApproveOrRejectClosing.fromValue(source);
    }
}
