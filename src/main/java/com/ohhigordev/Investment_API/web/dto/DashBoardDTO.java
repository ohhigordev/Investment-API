package com.ohhigordev.Investment_API.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashBoardDTO(
        BigDecimal totalInvested, // Quanto saiu do seu bolso
        BigDecimal currentTotalValue, // Quanto vale tudo hoje (preço de mercado)
        BigDecimal totalProfitLoss, // Lucro ou prejuízo em reais
        Double profitabilityPercentage, // Lucro ou prejuízo em %
        List<WalletItemDTO> items  // A lista detalhada que já fizemos
) {}
