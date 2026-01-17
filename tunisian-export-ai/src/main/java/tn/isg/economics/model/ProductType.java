package tn.isg.economics.model;

/**
 * Enumeration representing different types of Tunisian agricultural export products.
 * Each product type includes French and Arabic names for internationalization.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public enum ProductType {
    OLIVE_OIL("Huile d'olive", "زيت الزيتون", "OO", 3500.0),
    DATES("Dattes", "تمور", "DT", 2500.0),
    CITRUS_FRUITS("Agrumes", "حوامض", "CF", 800.0),
    WHEAT("Blé", "قمح", "WH", 350.0),
    TOMATOES("Tomates", "طماطم", "TM", 600.0),
    PEPPERS("Piments", "فلفل", "PP", 750.0),
    ALMONDS("Amandes", "لوز", "AL", 4500.0),
    PISTACHIOS("Pistaches", "فستق", "PI", 6000.0),
    FIGS("Figues", "تين", "FG", 1200.0),
    POMEGRANATES("Grenades", "رمان", "PG", 900.0);

    private final String frenchName;
    private final String arabicName;
    private final String code;
    private final double basePrice;

    /**
     * Constructs a ProductType with localized names and base price.
     *
     * @param frenchName French name of the product
     * @param arabicName Arabic name of the product
     * @param code Short code for the product
     * @param basePrice Base price per ton in TND
     */
    ProductType(String frenchName, String arabicName, String code, double basePrice) {
        this.frenchName = frenchName;
        this.arabicName = arabicName;
        this.code = code;
        this.basePrice = basePrice;
    }

    /**
     * Gets the French name of the product.
     * @return French name
     */
    public String getFrenchName() {
        return frenchName;
    }

    /**
     * Gets the Arabic name of the product.
     * @return Arabic name
     */
    public String getArabicName() {
        return arabicName;
    }

    /**
     * Gets the product code.
     * @return Product code
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets the base price per ton.
     * @return Base price in TND
     */
    public double getBasePrice() {
        return basePrice;
    }

    /**
     * Finds a ProductType by its code.
     *
     * @param code The product code to search for
     * @return The matching ProductType
     * @throws IllegalArgumentException if no match found
     */
    public static ProductType fromCode(String code) {
        for (ProductType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown product code: " + code);
    }

    /**
     * Checks if this product is a premium export (high value).
     * @return true if the base price exceeds 2000 TND/ton
     */
    public boolean isPremiumExport() {
        return basePrice > 2000.0;
    }
}

