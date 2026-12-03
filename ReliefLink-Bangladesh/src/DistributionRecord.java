/**
 * Represents a successfully completed relief distribution record stored in the
 * DistributionHistory singly linked list. Preserves area, administrative, hazard,
 * warning, and population details so areas remain searchable after completion.
 */
public class DistributionRecord {
    private String distributionId;
    private String requestId;
    private String areaId;
    private String areaName;
    private String division;
    private String district;
    private String upazila;
    private String unionOrWard;
    private String localityName;
    private String localityType;
    private String disasterType;
    private int affectedPopulation;
    private int affectedHouseholds;
    private int damageLevel;
    private int urgencyLevel;
    private String supplyId;
    private String supplyName;
    private int distributedQuantity;
    private String distributionPoint;
    private String distributionTimestamp;
    private String distributionStatus;

    // Preserved contextual metadata for area/event continuity
    private String unit;
    private String disasterEventName;
    private String localGovernmentType;
    private String coordinationLevel;
    private String roadAccessStatus;
    private String drinkingWaterStatus;
    private String shelterStatus;
    private String warningSource;
    private String warningReference;
    private String warningIssuedAt;
    private String bmdSignalReference;
    private String warningVerificationDate;
    private String warningNotes;

    public DistributionRecord() {
    }

    public DistributionRecord(
            String distributionId,
            String requestId,
            String areaId,
            String areaName,
            String division,
            String district,
            String upazila,
            String unionOrWard,
            String localityName,
            String localityType,
            String disasterType,
            int affectedPopulation,
            int affectedHouseholds,
            int damageLevel,
            int urgencyLevel,
            String supplyId,
            String supplyName,
            int distributedQuantity,
            String distributionPoint,
            String distributionTimestamp,
            String distributionStatus) {
        this.distributionId = distributionId;
        this.requestId = requestId;
        this.areaId = areaId;
        this.areaName = areaName;
        this.division = division;
        this.district = district;
        this.upazila = upazila;
        this.unionOrWard = unionOrWard;
        this.localityName = localityName;
        this.localityType = localityType;
        this.disasterType = disasterType;
        this.affectedPopulation = affectedPopulation;
        this.affectedHouseholds = affectedHouseholds;
        this.damageLevel = damageLevel;
        this.urgencyLevel = urgencyLevel;
        this.supplyId = supplyId;
        this.supplyName = supplyName;
        this.distributedQuantity = distributedQuantity;
        this.distributionPoint = distributionPoint;
        this.distributionTimestamp = distributionTimestamp;
        this.distributionStatus = distributionStatus;
    }

    /**
     * Reconstructs an AffectedArea view from this completed distribution record
     * so additional requests or search results can display full area details.
     */
    public AffectedArea toAffectedAreaSnapshot() {
        return new AffectedArea(
                areaId,
                areaName,
                division,
                district,
                upazila,
                localGovernmentType != null ? localGovernmentType : "Union Parishad",
                unionOrWard,
                "",
                localityName,
                localityType,
                disasterType,
                disasterEventName != null ? disasterEventName : "",
                affectedPopulation,
                affectedHouseholds,
                damageLevel,
                roadAccessStatus != null ? roadAccessStatus : "Unknown",
                drinkingWaterStatus != null ? drinkingWaterStatus : "Unknown",
                shelterStatus != null ? shelterStatus : "Unknown",
                coordinationLevel != null ? coordinationLevel : "Upazila",
                warningSource != null ? warningSource : "",
                warningReference != null ? warningReference : "",
                warningIssuedAt != null ? warningIssuedAt : "",
                bmdSignalReference != null ? bmdSignalReference : "",
                warningVerificationDate != null ? warningVerificationDate : "",
                warningNotes != null ? warningNotes : "",
                distributionTimestamp
        );
    }

    public String getDistributionId() { return distributionId; }
    public void setDistributionId(String distributionId) { this.distributionId = distributionId; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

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

    public String getUnionOrWard() { return unionOrWard; }
    public void setUnionOrWard(String unionOrWard) { this.unionOrWard = unionOrWard; }

    public String getLocalityName() { return localityName; }
    public void setLocalityName(String localityName) { this.localityName = localityName; }

    public String getLocalityType() { return localityType; }
    public void setLocalityType(String localityType) { this.localityType = localityType; }

    public String getDisasterType() { return disasterType; }
    public void setDisasterType(String disasterType) { this.disasterType = disasterType; }

    public int getAffectedPopulation() { return affectedPopulation; }
    public void setAffectedPopulation(int affectedPopulation) { this.affectedPopulation = affectedPopulation; }

    public int getAffectedHouseholds() { return affectedHouseholds; }
    public void setAffectedHouseholds(int affectedHouseholds) { this.affectedHouseholds = affectedHouseholds; }

    public int getDamageLevel() { return damageLevel; }
    public void setDamageLevel(int damageLevel) { this.damageLevel = damageLevel; }

    public int getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(int urgencyLevel) { this.urgencyLevel = urgencyLevel; }

    public String getSupplyId() { return supplyId; }
    public void setSupplyId(String supplyId) { this.supplyId = supplyId; }

    public String getSupplyName() { return supplyName; }
    public void setSupplyName(String supplyName) { this.supplyName = supplyName; }

    public int getDistributedQuantity() { return distributedQuantity; }
    public void setDistributedQuantity(int distributedQuantity) { this.distributedQuantity = distributedQuantity; }

    public String getDistributionPoint() { return distributionPoint; }
    public void setDistributionPoint(String distributionPoint) { this.distributionPoint = distributionPoint; }

    public String getDistributionTimestamp() { return distributionTimestamp; }
    public void setDistributionTimestamp(String distributionTimestamp) { this.distributionTimestamp = distributionTimestamp; }

    public String getDistributionStatus() { return distributionStatus; }
    public void setDistributionStatus(String distributionStatus) { this.distributionStatus = distributionStatus; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getDisasterEventName() { return disasterEventName; }
    public void setDisasterEventName(String disasterEventName) { this.disasterEventName = disasterEventName; }

    public String getLocalGovernmentType() { return localGovernmentType; }
    public void setLocalGovernmentType(String localGovernmentType) { this.localGovernmentType = localGovernmentType; }

    public String getCoordinationLevel() { return coordinationLevel; }
    public void setCoordinationLevel(String coordinationLevel) { this.coordinationLevel = coordinationLevel; }

    public String getRoadAccessStatus() { return roadAccessStatus; }
    public void setRoadAccessStatus(String roadAccessStatus) { this.roadAccessStatus = roadAccessStatus; }

    public String getDrinkingWaterStatus() { return drinkingWaterStatus; }
    public void setDrinkingWaterStatus(String drinkingWaterStatus) { this.drinkingWaterStatus = drinkingWaterStatus; }

    public String getShelterStatus() { return shelterStatus; }
    public void setShelterStatus(String shelterStatus) { this.shelterStatus = shelterStatus; }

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
}
