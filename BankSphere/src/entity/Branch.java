package entity;

public class Branch {
    private int branchId;
    private String branchName;
    private String city;

    public Branch() {
    }

    public Branch(int branchId, String branchName, String city) {
        this.branchId = branchId;
        this.branchName = branchName;
        this.city = city;
    }

    public int getBranchId() {
        return branchId;
    }

    public void setBranchId(int branchId) {
        this.branchId = branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    @Override
    public String toString() {
        return "Branch{branchId=" + branchId + ", branchName='" + branchName + "', city='" + city + "'}";
    }
}