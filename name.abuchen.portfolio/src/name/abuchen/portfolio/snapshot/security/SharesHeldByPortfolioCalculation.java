package name.abuchen.portfolio.snapshot.security;

import java.util.HashMap;
import java.util.Map;

import name.abuchen.portfolio.model.Portfolio;
import name.abuchen.portfolio.model.PortfolioTransaction;
import name.abuchen.portfolio.money.CurrencyConverter;

/* package */class SharesHeldByPortfolioCalculation extends Calculation
{
    private final Map<Portfolio, Long> sharesHeld = new HashMap<Portfolio, Long>();

    @Override
    public void visit(CurrencyConverter converter, CalculationLineItem.ValuationAtStart item)
    {
        sharesHeld.put((Portfolio) item.getOwner(),
                        item.getSecurityPosition().orElseThrow(IllegalArgumentException::new).getShares());
    }

    @Override
    public void visit(CurrencyConverter converter, CalculationLineItem.TransactionItem item, PortfolioTransaction t)
    {
        switch (t.getType())
        {
            case BUY:
            case DELIVERY_INBOUND:
            case TRANSFER_IN:
                sharesHeld.merge((Portfolio) item.getOwner(), t.getShares(), (sum, n) -> sum + n);
                break;
            case SELL:
            case DELIVERY_OUTBOUND:
            case TRANSFER_OUT:
                sharesHeld.merge((Portfolio) item.getOwner(), t.getShares(), (sum, n) -> sum - n);
                break;
            default:
                throw new UnsupportedOperationException();
        }
    }

    public Map<Portfolio, Long> getSharesHeld()
    {
        return sharesHeld;
    }
}
