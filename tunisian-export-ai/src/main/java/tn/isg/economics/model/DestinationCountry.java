package tn.isg.economics.model;

/**
 * Enumeration representing major destination countries for Tunisian agricultural exports.
 * Includes geographic and economic classification data.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public enum DestinationCountry {
    // European Union
    FRANCE("France", "FR", "EU", 1.0, true),
    ITALY("Italy", "IT", "EU", 1.0, true),
    SPAIN("Spain", "ES", "EU", 1.0, true),
    GERMANY("Germany", "DE", "EU", 1.0, true),
    BELGIUM("Belgium", "BE", "EU", 1.0, true),
    NETHERLANDS("Netherlands", "NL", "EU", 1.0, true),
    PORTUGAL("Portugal", "PT", "EU", 1.0, true),
    
    // Middle East & North Africa
    LIBYA("Libya", "LY", "MENA", 0.85, false),
    ALGERIA("Algeria", "DZ", "MENA", 0.90, false),
    MOROCCO("Morocco", "MA", "MENA", 0.88, false),
    EGYPT("Egypt", "EG", "MENA", 0.82, false),
    UAE("United Arab Emirates", "AE", "MENA", 1.1, false),
    SAUDI_ARABIA("Saudi Arabia", "SA", "MENA", 1.05, false),
    QATAR("Qatar", "QA", "MENA", 1.15, false),
    
    // Americas
    USA("United States", "US", "AMERICAS", 1.2, false),
    CANADA("Canada", "CA", "AMERICAS", 1.15, false),
    
    // Asia
    JAPAN("Japan", "JP", "ASIA", 1.25, false),
    CHINA("China", "CN", "ASIA", 0.95, false),
    SOUTH_KOREA("South Korea", "KR", "ASIA", 1.1, false),
    
    // Other
    UK("United Kingdom", "GB", "EUROPE", 1.05, false),
    RUSSIA("Russia", "RU", "EUROPE", 0.90, false);

    private final String displayName;
    private final String isoCode;
    private final String region;
    private final double priceMultiplier;
    private final boolean euMember;

    DestinationCountry(String displayName, String isoCode, String region, 
                       double priceMultiplier, boolean euMember) {
        this.displayName = displayName;
        this.isoCode = isoCode;
        this.region = region;
        this.priceMultiplier = priceMultiplier;
        this.euMember = euMember;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIsoCode() {
        return isoCode;
    }

    public String getRegion() {
        return region;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    public boolean isEuMember() {
        return euMember;
    }

    /**
     * Checks if this is a premium market (higher prices).
     * @return true if price multiplier > 1.0
     */
    public boolean isPremiumMarket() {
        return priceMultiplier > 1.0;
    }

    /**
     * Finds a country by its ISO code.
     *
     * @param isoCode The 2-letter ISO code
     * @return Matching DestinationCountry
     * @throws IllegalArgumentException if not found
     */
    public static DestinationCountry fromIsoCode(String isoCode) {
        for (DestinationCountry country : values()) {
            if (country.isoCode.equalsIgnoreCase(isoCode)) {
                return country;
            }
        }
        throw new IllegalArgumentException("Unknown country ISO code: " + isoCode);
    }

    /**
     * Gets all countries in a specific region.
     *
     * @param region The region to filter by
     * @return Array of countries in the region
     */
    public static DestinationCountry[] getByRegion(String region) {
        return java.util.Arrays.stream(values())
            .filter(c -> c.region.equalsIgnoreCase(region))
            .toArray(DestinationCountry[]::new);
    }
}

