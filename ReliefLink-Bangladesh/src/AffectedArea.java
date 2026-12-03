/**
 * Represents an affected community/area in Bangladesh with its administrative
 * hierarchy, disaster context, impact metrics, and manual warning references.
 *
 * Note: Academic simulation model; administrative classifications (DDMC, UZDMC,
 * UDMC, PDMC, CCDMC) are used strictly for reporting categorization.
 */
public class AffectedArea {
    private String areaId;
    private String areaName;
    private String division;
    private String district;
    private String upazila;
    private String localGovernmentType; // Union Parishad, Pourashava, City Corporation
    private String unionName;
    private String wardNumber;
    private String localityName;
    private String localityType;        // Village, Mahalla, Char, Haor, Hill locality, Coastal locality, Other
    private String disasterType;
    private String disasterEventName;
    private int affectedPopulation;
    private int affectedHouseholds;
    private int damageLevel;            // 1 = Minor .. 5 = Extreme
    private String roadAccessStatus;
    private String drinkingWaterStatus;
    private String shelterStatus;
    private String coordinationLevel;   // District, Upazila, Union, Pourashava, City Corporation Ward
    private String warningSource;
    private String warningReference;
    private String warningIssuedAt;
    private String bmdSignalReference;
    private String warningVerificationDate;
    private String warningNotes;
    private String registrationTimestamp;

    public AffectedArea() {
    }

    public AffectedArea(
            String areaId,
            String areaName,
            String division,
            String district,
            String upazila,
            String localGovernmentType,
            String unionName,
            String wardNumber,
            String localityName,
            String localityType,
            String disasterType,
            String disasterEventName,
            int affectedPopulation,
            int affectedHouseholds,
            int damageLevel,
            String roadAccessStatus,
            String drinkingWaterStatus,
            String shelterStatus,
            String coordinationLevel,
            String warningSource,
            String warningReference,
            String warningIssuedAt,
            String bmdSignalReference,
            String warningVerificationDate,
            String warningNotes,
            String registrationTimestamp) {
        this.areaId = areaId;
        this.areaName = areaName;
        this.division = division;
        this.district = district;
        this.upazila = upazila;
        this.localGovernmentType = localGovernmentType;
        this.unionName = unionName;
        this.wardNumber = wardNumber;
        this.localityName = localityName;
        this.localityType = localityType;
        this.disasterType = disasterType;
        this.disasterEventName = disasterEventName;
        this.affectedPopulation = affectedPopulation;
        this.affectedHouseholds = affectedHouseholds;
        this.damageLevel = damageLevel;
        this.roadAccessStatus = roadAccessStatus;
        this.drinkingWaterStatus = drinkingWaterStatus;
        this.shelterStatus = shelterStatus;
        this.coordinationLevel = coordinationLevel;
        this.warningSource = warningSource;
        this.warningReference = warningReference;
        this.warningIssuedAt = warningIssuedAt;
        this.bmdSignalReference = bmdSignalReference;
        this.warningVerificationDate = warningVerificationDate;
        this.warningNotes = warningNotes;
        this.registrationTimestamp = registrationTimestamp;
    }

    public AffectedArea copy() {
        return new AffectedArea(
                areaId, areaName, division, district, upazila,
                localGovernmentType, unionName, wardNumber, localityName, localityType,
                disasterType, disasterEventName, affectedPopulation, affectedHouseholds, damageLevel,
                roadAccessStatus, drinkingWaterStatus, shelterStatus, coordinationLevel,
                warningSource, warningReference, warningIssuedAt, bmdSignalReference,
                warningVerificationDate, warningNotes, registrationTimestamp
        );
    }

    public String getUnionOrWardDisplay() {
        String u = unionName == null ? "" : unionName.trim();
        String w = wardNumber == null ? "" : wardNumber.trim();
        String formattedWard = w;
        if (!w.isEmpty() && !w.toLowerCase().startsWith("ward")) {
            formattedWard = "Ward " + w;
        }
        if (!u.isEmpty() && !formattedWard.isEmpty()) {
            return u + " (" + formattedWard + ")";
        }
        if (!u.isEmpty()) {
            return u;
        }
        if (!formattedWard.isEmpty()) {
            return formattedWard;
        }
        return "-";
    }

    public String getCoordinationCommitteeCode() {
        if (coordinationLevel == null) {
            return "DDMC";
        }
        switch (coordinationLevel) {
            case "District":
                return "DDMC";
            case "Upazila":
                return "UZDMC";
            case "Union":
                return "UDMC";
            case "Pourashava":
                return "PDMC";
            case "City Corporation Ward":
                return "CCDMC";
            default:
                return coordinationLevel;
        }
    }

    public static String getDamageLabel(int level) {
        switch (level) {
            case 5:
                return "Extreme";
            case 4:
                return "Severe";
            case 3:
                return "Significant";
            case 2:
                return "Moderate";
            case 1:
                return "Minor";
            default:
                return "Unknown";
        }
    }

    public String getAreaId() { return areaId; }
    public void setAreaId(String areaId) { this.areaId = areaId; }

    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }

    public String getDivision() { return division; }
    public void setDivision(String division) { this.division = division; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getUpazila() { return upazila; }
    public void setUpazila(String upazila) { this.upazila = upazila; }

    public String getLocalGovernmentType() { return localGovernmentType; }
    public void setLocalGovernmentType(String localGovernmentType) { this.localGovernmentType = localGovernmentType; }

    public String getUnionName() { return unionName; }
    public void setUnionName(String unionName) { this.unionName = unionName; }

    public String getWardNumber() { return wardNumber; }
    public void setWardNumber(String wardNumber) { this.wardNumber = wardNumber; }

    public String getLocalityName() { return localityName; }
    public void setLocalityName(String localityName) { this.localityName = localityName; }

    public String getLocalityType() { return localityType; }
    public void setLocalityType(String localityType) { this.localityType = localityType; }

    public String getDisasterType() { return disasterType; }
    public void setDisasterType(String disasterType) { this.disasterType = disasterType; }

    public String getDisasterEventName() { return disasterEventName; }
    public void setDisasterEventName(String disasterEventName) { this.disasterEventName = disasterEventName; }

    public int getAffectedPopulation() { return affectedPopulation; }
    public void setAffectedPopulation(int affectedPopulation) { this.affectedPopulation = affectedPopulation; }

    public int getAffectedHouseholds() { return affectedHouseholds; }
    public void setAffectedHouseholds(int affectedHouseholds) { this.affectedHouseholds = affectedHouseholds; }

    public int getDamageLevel() { return damageLevel; }
    public void setDamageLevel(int damageLevel) { this.damageLevel = damageLevel; }

    public String getRoadAccessStatus() { return roadAccessStatus; }
    public void setRoadAccessStatus(String roadAccessStatus) { this.roadAccessStatus = roadAccessStatus; }

    public String getDrinkingWaterStatus() { return drinkingWaterStatus; }
    public void setDrinkingWaterStatus(String drinkingWaterStatus) { this.drinkingWaterStatus = drinkingWaterStatus; }

    public String getShelterStatus() { return shelterStatus; }
    public void setShelterStatus(String shelterStatus) { this.shelterStatus = shelterStatus; }

    public String getCoordinationLevel() { return coordinationLevel; }
    public void setCoordinationLevel(String coordinationLevel) { this.coordinationLevel = coordinationLevel; }

    public String getWarningSource() { return warningSource; }
    public void setWarningSource(String warningSource) { this.warningSource = warningSource; }

    public String getWarningReference() { return warningReference; }
    public void setWarningReference(String warningReference) { this.warningReference = warningReference; }

    public String getWarningIssuedAt() { return warningIssuedAt; }
    public void setWarningIssuedAt(String warningIssuedAt) { this.warningIssuedAt = warningIssuedAt; }

    public String getBmdSignalReference() { return bmdSignalReference; }
    public void setBmdSignalReference(String bmdSignalReference) { this.bmdSignalReference = bmdSignalReference; }

    public String getWarningVerificationDate() { return warningVerificationDate; }
    public void setWarningVerificationDate(String warningVerificationDate) { this.warningVerificationDate = warningVerificationDate; }

    public String getWarningNotes() { return warningNotes; }
    public void setWarningNotes(String warningNotes) { this.warningNotes = warningNotes; }

    public String getRegistrationTimestamp() { return registrationTimestamp; }
    public void setRegistrationTimestamp(String registrationTimestamp) { this.registrationTimestamp = registrationTimestamp; }
}
