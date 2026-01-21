package com.banking.credit.bo;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.banking.credit.dao.CreditCustomized;
import com.banking.credit.dao.CustomerCustomized;
import com.banking.credit.dao.ICreditDAO;
import com.banking.credit.dao.ICustomerDAO;
import com.banking.credit.dto.CreditRequest;
import com.banking.credit.entity.Creditcards;
import com.banking.credit.entity.Customers;
import com.banking.credit.exception.CreditCardException;
@Component
public class CreditBO {

    @Autowired
    private ICreditDAO cr;

    @Autowired
    private ICustomerDAO customerDAO;
    private static final Logger logger = LoggerFactory.getLogger(CreditBO.class);
    
    public List<Creditcards> findByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new CreditCardException("Status cannot be empty");
        }

        List<String> allowed = List.of("active", "approved", "blocked", "expired");
        if (!allowed.contains(status.toLowerCase())) {
            throw new CreditCardException("Invalid status: " + status);
        }

        return cr.findByStatus(status);
    }

    
    public List<Creditcards> findByCardType(String type) {
        if (type == null || type.trim().isEmpty()) {
            throw new CreditCardException("Card type cannot be empty");
        }

        List<String> allowed = List.of("gold", "silver", "platinum", "dimond");
        if (!allowed.contains(type.toLowerCase())) {
            throw new CreditCardException("Invalid card type: " + type);
        }

        return cr.findByCardType(type);
    }

    public Creditcards insert(CreditRequest c) {
        logger.info("Inserting new credit card: {}", c);

        try {
            if (c == null) {
                throw new CreditCardException("Credit request cannot be null");
            }

            if (c.getCardType() == null || c.getCardType().trim().isEmpty()) {
                throw new CreditCardException("Card type cannot be blank");
            }

            List<String> allowed = List.of("gold", "silver", "platinum", "diamond");
            if (!allowed.contains(c.getCardType().toLowerCase())) {
                throw new CreditCardException("Invalid card type: " + c.getCardType());
            }

            if (c.getStatus() == null || c.getStatus().trim().isEmpty()) {
                throw new CreditCardException("Status cannot be blank");
            }

            List<String> allowedStatus = List.of("active", "inactive");
            if (!allowedStatus.contains(c.getStatus().toLowerCase())) {
                throw new CreditCardException("Invalid status: " + c.getStatus());
            }

            if (c.getCreditLimit() == null || c.getCreditLimit().compareTo(BigDecimal.ZERO) <= 0) {
                throw new CreditCardException("Credit limit must be positive");
            }

            if (c.getCustomerId() == null) {
                throw new CreditCardException("Customer ID is required");
            }

            Customers customer = customerDAO.findById(c.getCustomerId())
                    .orElseThrow(() -> new CreditCardException("Customer not found with ID: " + c.getCustomerId()));

            if (c.getIssueDate() == null) {
                throw new CreditCardException("Issue date cannot be null");
            }

            if (c.getIssueDate().isAfter(LocalDate.now())) {
                throw new CreditCardException("Issue date cannot be in the future");
            }

            Creditcards card = new Creditcards();
            card.setCustomerId(customer);
            card.setCardType(c.getCardType());
            card.setStatus(c.getStatus());
            card.setCreditLimit(c.getCreditLimit());
            card.setIssueDate(c.getIssueDate());

            Creditcards saved = cr.save(card);
            logger.info("Card saved successfully: {}", saved);
            return saved;

        } catch (CreditCardException e) {
            logger.error("Validation failed during insert: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error while inserting card: {}", e.getMessage());
            throw new CreditCardException("Internal server error", e);
        }
    }
    public int updateCardStatus(Integer cardId, String status) {
        if (cardId == null || cardId <= 0) {
            throw new CreditCardException("Invalid Card ID");
        }

        if (status == null || status.trim().isEmpty()) {
            throw new CreditCardException("Status cannot be empty");
        }

        int updated = cr.updateCardStatus(cardId, status);

        if (updated == 0) {
            throw new CreditCardException("No card found with ID: " + cardId);
        }

        return updated;
    }

    
    public Creditcards findCard(Integer cardId) {
        if (cardId == null || cardId <= 0) {
            throw new CreditCardException("Invalid card ID");
        }

        return cr.findById(cardId)
                .orElseThrow(() -> new CreditCardException("Card not found with ID: " + cardId));
    }

    
    public List<CreditCustomized> fetchAll() {
        return cr.fetchAllCustomized();
    }

    public void deleteByCardId(Integer cardId) {
        if (cardId == null || cardId <= 0) {
            throw new CreditCardException("Invalid card ID");
        }

        if (!cr.existsById(cardId)) {
            throw new CreditCardException("Cannot delete — Card ID not found: " + cardId);
        }

        cr.deleteByCardId(cardId);
    }

    
    public List<Creditcards> findCardsByCustomer(Integer customerId) {
        if (customerId == null || customerId <= 0) {
            throw new CreditCardException("Invalid customer ID");
        }

        return cr.findCardsByCustomerId(customerId);
    }

    
    public Long countCardsByCustomer(Integer customerId) {
        if (customerId == null || customerId <= 0) {
            throw new CreditCardException("Invalid customer ID");
        }

        Long count = cr.countCards(customerId);
        return count != null ? count : 0L;
    }

   
    public List<Creditcards> findCardsWithLimitGreaterThan(BigDecimal limit) {
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CreditCardException("Credit limit must be positive");
        }

        return cr.findCardsWithLimitGreaterThan(limit);
    }

   
    public List<Creditcards> findCardsWithLimitLessThan(BigDecimal limit) {
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CreditCardException("Limit must be positive");
        }

        return cr.findCardsWithLimitLessThan(limit);
    }

  
    public List<Creditcards> findAllCardsOrderByLimitDesc() {
        return cr.findAllCardsOrderByLimitDesc();
    }

    
    public List<Creditcards> findCardsByLimitRange(BigDecimal min, BigDecimal max) {
        if (min == null || max == null || min.compareTo(max) > 0) {
            throw new CreditCardException("Invalid credit limit range");
        }

        return cr.findCardsByLimitRange(min, max);
    }

   
    public BigDecimal getMaxLimit(Integer customerId) {
        return cr.maxLimit(customerId);
    }

    public BigDecimal getMinLimit(Integer customerId) {
        return cr.minLimit(customerId);
    }

    public List<Object[]> groupedTotals() {
        return cr.totalLimitGroupedByCustomer();
    }

    public List<Object[]> highTotal(BigDecimal limit) {
        return cr.customersWithHighTotal(limit);
    }
    
    public List<CreditCustomized> findCardsByIssueDate(LocalDate issueDate) {
        if (issueDate == null) {
            throw new CreditCardException("Issue date cannot be null");
        }
        return cr.findCardsByIssueDate(issueDate);
    }
    
    public List<CustomerCustomized> getAllCustomersWithCards() {
        List<CustomerCustomized> result = cr.findAllCustomersWithCardsLeftJoin();

        if (result == null || result.isEmpty()) {
            throw new CreditCardException("No customer or card data found.");
        }

        return result;
    }
}
