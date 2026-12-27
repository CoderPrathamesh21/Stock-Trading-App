package com.trading.portfolioservice.service;

import com.trading.portfolioservice.client.MarketDataClient;
import com.trading.portfolioservice.entity.Holding;
import com.trading.portfolioservice.repo.PortfolioRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioRepo portfolioRepo;
    private final MarketDataClient marketDataClient;

    public Map<String, Object> getPortfolio(String userId) {

        List<Holding> holdings = portfolioRepo.findByUserId(userId);

        List<Map<String, Object>> portfolioItems = new ArrayList<>();
        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal currentValue = BigDecimal.ZERO;

        for (Holding holding : holdings) {
            try {
                //get current market price
                Map<String, Object> priceData = marketDataClient.getStockPrice(holding.getSymbol());

                BigDecimal currentPrice = new BigDecimal(priceData.get("price").toString());
                BigDecimal holdingValue = currentValue.multiply(BigDecimal.valueOf(holding.getQuantity()));
                BigDecimal invested = holding.getTotalInvested();
                BigDecimal profitNLoss = holdingValue.subtract(invested);
                BigDecimal profitNLossPercent = profitNLoss.divide(invested, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);

                Map<String, Object> portfolioItem = new HashMap<>();
                portfolioItem.put("symbol", holding.getSymbol());
                portfolioItem.put("quantity", holding.getQuantity());
                portfolioItem.put("averageBuyPrice", holding.getAverageBuyPrice());
                portfolioItem.put("currentPrice", currentPrice);
                portfolioItem.put("currentValue", holdingValue);
                portfolioItem.put("invested", invested);
                portfolioItem.put("profitNLoss", profitNLoss);
                portfolioItem.put("profitNLossPercent", profitNLossPercent);
                portfolioItem.put("isProfit", profitNLoss.compareTo(BigDecimal.ZERO) > 0);

                portfolioItems.add(portfolioItem);

                totalInvested = totalInvested.add(invested);
                currentValue = currentValue.add(holdingValue);

            } catch (Exception e) {
                log.error("Error fetching price for {} : {}", holding.getSymbol(), e.getMessage());
            }
        }

        BigDecimal totalPnl = currentValue.subtract(totalInvested);
        BigDecimal totalPnlPercent = totalInvested.compareTo(BigDecimal.ZERO) > 0
                ? totalPnl.divide(totalInvested, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        Map<String, Object> portfolio = new HashMap<>();
        portfolio.put("userId", userId);
        portfolio.put("holdings", portfolioItems);
        portfolio.put("totalInvested", totalInvested);
        portfolio.put("currentValue", currentValue);
        portfolio.put("totalPnl", totalPnl);
        portfolio.put("totalPnlPercent", totalPnlPercent);
        portfolio.put("isProfit", totalPnl.compareTo(BigDecimal.ZERO) > 0);

        return portfolio;
    }
}
