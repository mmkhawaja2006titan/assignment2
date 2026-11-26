package app;

import java.util.ArrayList;
import java.util.Scanner;
import model.*;

/* Console interface: customers and jobs are entered at run time. */
public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static boolean inputEnded;
    private static final ArrayList<Job> jobs = new ArrayList<>();
    private static final Staff[] staffMembers = {
        new JuniorOperator("S01", "Bilal Ahmed"),
        new SeniorOperator("S02", "Sana Malik")
    };

    public static void main(String[] args) {
        System.out.println("PixelPoint Studio - Image Editor");
        System.out.println("Jobs stay in memory until the program exits. Saved images stay on disk.");
        boolean running = true;
        while (running && !inputEnded) {
            System.out.println("\n1. Create job\n2. Open existing job\n3. List jobs\n0. Exit");
            int choice = readInt("Choice: ");
            if (inputEnded) break;
            switch (choice) {
                case 1:
                    Job job = createJob();
                    if (job != null) {
                        jobs.add(job);
                        jobMenu(job);
                    }
                    break;
                case 2:
                    listJobs();
                    int number = readInt("Enter job number: ");
                    Job found = null;
                    for (Job candidate : jobs)
                        if (candidate.getJobNumber() == number) found = candidate;
                    if (found == null) System.out.println("Job not found.");
                    else jobMenu(found);
                    break;
                case 3:
                    listJobs();
                    break;
                case 0:
                    boolean unsaved = false;
                    for (Job candidate : jobs)
                        if (candidate.getImageCount() > 0 && !candidate.allSaved()) unsaved = true;
                    if (unsaved) {
                        String answer = readLine("There are unsaved images. Exit anyway? (yes/no): ");
                        if (answer == null || !answer.equalsIgnoreCase("yes")) break;
                    }
                    running = false;
                    break;
                default:
                    System.out.println("Choose a listed menu number.");
            }
        }
        for (Job job : jobs) job.closePreviews();
        System.out.println("Program closed. Saved image files remain on disk.");
        /* Shut down ImageJ worker threads after the user leaves the console. */
        System.exit(0);
    }

    private static Job createJob() {
        String name = readLine("Customer name: ");
        while (!inputEnded && !Job.validName(name)) {
            System.out.println("Customer name cannot be empty.");
            name = readLine("Customer name: ");
        }
        if (inputEnded) return null;
        String phone = readLine("Phone (11 digits, e.g. 0300-1234567): ");
        while (!inputEnded && !Job.validPhone(phone)) {
            System.out.println("Use 11 digits, optionally with a hyphen after the first four.");
            phone = readLine("Phone: ");
        }
        if (inputEnded) return null;
        String[] services = Job.getServices();
        for (int i = 0; i < services.length; i++) System.out.println((i + 1) + ". " + services[i]);
        int service = readChoice("Service: ", services.length);
        if (inputEnded) return null;
        for (int i = 0; i < staffMembers.length; i++) {
            Staff person = staffMembers[i];
            System.out.println((i + 1) + ". " + person.getName() + " (" + person.getId()
                + ", " + person.getRole() + ")");
        }
        int staff = readChoice("Staff: ", staffMembers.length);
        if (inputEnded) return null;
        Job job = Job.create(name, phone, service - 1, staffMembers[staff - 1]);
        if (job != null) System.out.println("Created job " + job.getJobNumber());
        return job;
    }

    private static void listJobs() {
        if (jobs.isEmpty()) System.out.println("No jobs created yet.");
        for (Job job : jobs) System.out.println(job.getJobNumber() + " | " + job.getCustomerName()
            + " | " + job.getStaff().getName() + " | " + job.getImageCount() + " images | Rs "
            + job.getTotalCharge() + " | " + (job.isFinished() ? "Finished" : "In progress"));
    }

    private static void jobMenu(Job job) {
        while (!inputEnded) {
            System.out.println("\nJob " + job.getJobNumber() + " - " + job.getCustomerName());
            System.out.println("1. Add image\n2. Show image and information\n3. Apply operation"
                + "\n4. Image history\n5. Save image\n6. Print slip\n7. Finish job\n0. Back");
            int choice = readInt("Choice: ");
            if (inputEnded || choice == 0) return;
            if (choice == 1) {
                job.addImage(readLine("Full image path (no quotes): "));
            } else if (choice == 6) {
                job.printSlip();
            } else if (choice == 7) {
                job.finish();
            } else if (choice >= 2 && choice <= 5) {
                int index = chooseImage(job);
                if (index < 0) continue;
                JobImage image = job.getImage(index);
                switch (choice) {
                    case 2:
                        image.printInfo();
                        image.show();
                        break;
                    case 3:
                        applyOperation(job, index);
                        break;
                    case 4:
                        image.displayHistory();
                        break;
                    case 5:
                        String folder = readLine("Existing output folder (no quotes): ");
                        if (inputEnded) return;
                        System.out.println("1. PNG\n2. TIFF");
                        int format = readChoice("Format: ", 2);
                        if (inputEnded) return;
                        if (format == 1) image.save(job.getJobNumber(), folder);
                        else image.save(job.getJobNumber(), folder, "TIFF");
                        break;
                    default:
                        break;
                }
            } else {
                System.out.println("Choose a listed menu number.");
            }
        }
    }

    private static int chooseImage(Job job) {
        if (job.getImageCount() == 0) {
            System.out.println("Add an image first.");
            return -1;
        }
        for (int i = 0; i < job.getImageCount(); i++) {
            System.out.print((i + 1) + ". ");
            job.getImage(i).printInfo();
        }
        int choice = readInt("Image number: ");
        if (choice < 1 || choice > job.getImageCount()) {
            System.out.println("Invalid image number.");
            return -1;
        }
        return choice - 1;
    }

    private static void applyOperation(Job job, int index) {
        if (job.isFinished()) {
            System.out.println("Finished jobs cannot be changed.");
            return;
        }
        ImageOperation[] operations = {
            new GrayscaleOperation(),
            new InvertOperation(),
            new GaussianBlurOperation(),
            new MedianFilterOperation(),
            new SharpenOperation(),
            new FindEdgesOperation(),
            new CropOperation()
        };
        for (int i = 0; i < operations.length; i++) {
            ImageOperation op = operations[i];
            System.out.println((i + 1) + ". " + op.getName() + " - " + op.getDescription()
                + " - Rs " + op.getCharge());
        }
        int choice = readChoice("Operation: ", operations.length);
        if (inputEnded) return;
        ImageOperation operation = operations[choice - 1];
        if (!job.getStaff().canUse(operation)) {
            System.out.println(operation.getName() + " refused: junior staff may use only basic operations.");
            return;
        }
        String[] parameterNames = operation.getParameterNames();
        double[] values = new double[parameterNames.length];
        for (int i = 0; i < parameterNames.length; i++) {
            values[i] = readDouble(parameterNames[i] + ": ");
        }
        if (!inputEnded) {
            boolean success = job.apply(index, operation, values);
            if (success) {
                job.getImage(index).printInfo();
                job.getImage(index).show();
            }
        }
    }

    /* Line-based reading avoids the leftover-newline problem of mixed Scanner calls. */
    private static String readLine(String prompt) {
        if (inputEnded) return null;
        System.out.print(prompt);
        if (!input.hasNextLine()) {
            inputEnded = true;
            return null;
        }
        return input.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (!inputEnded) {
            String line = readLine(prompt);
            if (line == null) return -1;
            Scanner number = new Scanner(line);
            if (number.hasNextInt()) {
                int result = number.nextInt();
                if (!number.hasNext()) {
                    number.close();
                    return result;
                }
            }
            number.close();
            System.out.println("Enter one whole number.");
        }
        return -1;
    }

    private static double readDouble(String prompt) {
        while (!inputEnded) {
            String line = readLine(prompt);
            if (line == null) return Double.NaN;
            Scanner number = new Scanner(line);
            if (number.hasNextDouble()) {
                double result = number.nextDouble();
                if (!number.hasNext() && Double.isFinite(result)) {
                    number.close();
                    return result;
                }
            }
            number.close();
            System.out.println("Enter one finite number, for example 2 or 1.5.");
        }
        return Double.NaN;
    }

    private static int readChoice(String prompt, int maximum) {
        while (!inputEnded) {
            int choice = readInt(prompt);
            if (choice >= 1 && choice <= maximum) return choice;
            if (!inputEnded) System.out.println("Choose from 1 to " + maximum + ".");
        }
        return -1;
    }
}
