package model;

/**
 * Model class representing a recruiting Company in the companies table.
 */
public class Company {

    private int companyId;
    private String companyName;
    private String jobRole;
    private String location;

    public Company() {
    }

    public Company(String companyName, String jobRole, String location) {
        this.companyName = companyName;
        this.jobRole = jobRole;
        this.location = location;
    }

    public Company(int companyId, String companyName, String jobRole, String location) {
        this(companyName, jobRole, location);
        this.companyId = companyId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    @Override
    public String toString() {
        return "Company ID   : " + companyId + "\n"
                + "Company Name : " + companyName + "\n"
                + "Job Role     : " + jobRole + "\n"
                + "Location     : " + location;
    }
}
