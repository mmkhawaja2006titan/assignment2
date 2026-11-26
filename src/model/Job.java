package model;

import java.time.LocalDateTime;
import java.util.ArrayList;

/* Owns a validated customer order, its assigned staff, images and bill. */
public class Job {
    private static int nextNumber = 1042;
    private int jobNumber;
    private String customerName;
    private String phone;
    private String serviceType;
    private Staff staff;
    private LocalDateTime dateReceived;
    private ArrayList<JobImage> images = new ArrayList<JobImage>();
    private boolean finished;

    private Job(String name, String phone, String service, Staff staff) {
        jobNumber = nextNumber++;
        customerName = name.trim();
        this.phone = phone.trim();
        serviceType = service;
        this.staff = staff;
        dateReceived = LocalDateTime.now();
    }

    public static String[] getServices() {
        return new String[] {"ID photo", "Photo restoration", "Document clean-up", "Product photo"};
    }

    public static boolean validName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    /* Accepts 11 digits, or four digits, one hyphen and seven digits. */
    public static boolean validPhone(String phone) {
        if (phone == null) {
            return false;
        }
        String value = phone.trim();
        if (value.length() == 12) {
            if (value.charAt(4) != '-') {
                return false;
            }
            value = value.substring(0, 4) + value.substring(5);
        }
        if (value.length() != 11) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) < '0' || value.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }

    /* A failed creation returns null and does not consume a job number. */
    public static Job create(String name, String phone, int serviceIndex, Staff staff) {
        String[] services = getServices();
        if (!validName(name) || !validPhone(phone) || serviceIndex < 0
                || serviceIndex >= services.length || staff == null) {
            System.out.println("Invalid customer details, service or staff.");
            return null;
        }
        return new Job(name, phone, services[serviceIndex], staff);
    }

    public int getJobNumber() {
        return jobNumber;
    }
    public Staff getStaff() {
        return staff;
    }
    public String getCustomerName() {
        return customerName;
    }
    public int getImageCount() {
        return images.size();
    }
    public boolean isFinished() {
        return finished;
    }

    public JobImage getImage(int index) {
        if (index < 0 || index >= images.size()) {
            return null;
        }
        return images.get(index);
    }

    public boolean addImage(String path) {
        if (finished) {
            System.out.println("Finished jobs cannot be changed.");
            return false;
        }
        JobImage image = JobImage.load(path);
        if (image == null) {
            return false;
        }
        images.add(image);
        image.printInfo();
        image.show();
        return true;
    }

    public boolean apply(int index, ImageOperation operation, double[] values) {
        JobImage image = getImage(index);
        if (finished || image == null) {
            System.out.println("Select an image in an unfinished job first.");
            return false;
        }
        return image.apply(operation, staff, values);
    }

    public int getTotalCharge() {
        int total = 0;
        for (int i = 0; i < images.size(); i++) {
            total = total + images.get(i).getTotalCharge();
        }
        return total;
    }

    public boolean allSaved() {
        if (images.isEmpty()) {
            return false;
        }
        for (int i = 0; i < images.size(); i++) {
            if (!images.get(i).isSaved()) {
                return false;
            }
        }
        return true;
    }

    /* Do not declare a job finished until every current image has been saved. */
    public boolean finish() {
        if (!allSaved()) {
            System.out.println("Add at least one image and save every current result before finishing.");
            return false;
        }
        finished = true;
        printSlip();
        return true;
    }

    public void printSlip() {
        if (finished) {
            System.out.println("\nFINAL JOB SLIP ");
        } else {
            System.out.println("\n DRAFT JOB SLIP ");
        }
        System.out.println("Job: " + jobNumber + " | Customer: " + customerName);
        System.out.println("Phone: " + phone + " | Service: " + serviceType);
        System.out.println("Received: " + dateReceived);
        System.out.println("Staff: " + staff.getName() + " (" + staff.getId() + ")");
        for (int i = 0; i < images.size(); i++) {
            JobImage image = images.get(i);
            System.out.println("\nImage: " + image.getFileName());
            image.displayHistory();
            if (image.isSaved()) {
                System.out.println("Output: " + image.getSavedPath());
            } else {
                System.out.println("Current result has NOT been saved.");
            }
        }
        System.out.println("\nTOTAL: Rs " + getTotalCharge());
    }

    public void closePreviews() {
        for (int i = 0; i < images.size(); i++) {
            images.get(i).closePreview();
        }
    }
}
