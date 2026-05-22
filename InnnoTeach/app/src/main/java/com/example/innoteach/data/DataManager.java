package com.example.innoteach.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.innoteach.models.Course;
import com.example.innoteach.models.Module;
import com.example.innoteach.models.Question;
import com.example.innoteach.models.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DataManager {
    private static DataManager instance;
    private List<Course> courses;
    private List<Module> modules;
    private List<Question> questions;
    private List<User> users;
    private User currentUser;
    private SharedPreferences prefs;
    private DatabaseReference mDatabase;

    private DataManager(Context context) {
        prefs = context.getSharedPreferences("InnoTeachPrefs", Context.MODE_PRIVATE);
        mDatabase = FirebaseDatabase.getInstance().getReference();
        initData();
        checkSavedUser();
        syncWithFirebase();
    }

    public static synchronized DataManager getInstance(Context context) {
        if (instance == null) {
            instance = new DataManager(context.getApplicationContext());
        }
        return instance;
    }

    public static DataManager getInstance() {
        return instance;
    }

    private void initData() {
        // Upgrade check for version 5 curriculum additions (driving lecture slides)
        int savedVersion = prefs.getInt("curriculum_version", 0);
        int targetVersion = 5;
        if (savedVersion < targetVersion) {
            prefs.edit()
                .remove("saved_courses")
                .remove("saved_modules")
                .remove("saved_questions")
                .putInt("curriculum_version", targetVersion)
                .apply();
        }

        // Load or initialize Courses
        if (prefs.contains("saved_courses")) {
            loadCoursesFromPrefs();
        } else {
            courses = new ArrayList<>();
            courses.add(new Course("css", "Computer Systems Servicing (CSS)", "Professional guide for PC hardware assembly, networking setups, and server system configurations.", android.R.drawable.ic_menu_manage));
            courses.add(new Course("fbs", "Food and Beverage Services (FBS)", "Etiquette guide for table layout settings, napkins, and guest interaction standards.", android.R.drawable.ic_menu_gallery));
            courses.add(new Course("driving", "Driving (NC II & NC III)", "Practical guide to traffic regulations, road safety indicators, and vehicle maintenance.", android.R.drawable.ic_menu_directions));
            saveCoursesToPrefs();
        }

        // Load or initialize Modules
        if (prefs.contains("saved_modules")) {
            loadModulesFromPrefs();
        } else {
            modules = new ArrayList<>();
            
            // --- REAL CSS MODULES ---
            modules.add(new Module("css_m1", "css", "PC Hardware Installation & Assembly", 
                "Comprehensive Guide to Personal Computer Assembly & Safety:\n\n" +
                "1. PRE-ASSEMBLY & ESD PROTECTION:\n" +
                "Before handling any component, establish a static-free workspace. Wear an Anti-Static Wrist Strap and clip the alligator end to an unpainted metal surface of the grounded PC case. Electrostatic Discharge (ESD) can permanently damage microchip paths at levels undetectable to humans. Keep components inside anti-static bags until installation.\n\n" +
                "2. CENTRAL PROCESSING UNIT (CPU) INSTALLATION:\n" +
                "Locate the CPU socket on the motherboard. Lift the retention arm. Identify the gold triangle indicator on one corner of the CPU and align it with the matching triangle on the socket (Pin 1 alignment). Lower the CPU straight down into the socket without applying downward pressure. Ensure it sits flush, then lower and lock the retention arm under the hook.\n\n" +
                "3. THERMAL PASTE & HEATSINK MOUNTING:\n" +
                "Thermal interface material (thermal paste) fills microscopic air gaps between the CPU integrated heat spreader (IHS) and the heatsink. Apply a pea-sized amount (approx. 5-6mm diameter) in the exact center of the CPU. Do not spread it manually. Mount the heatsink/fan assembly on top, securing it in a cross-pattern (diagonal screws) to distribute paste evenly. Connect the fan power cable to the motherboard's 'CPU_FAN' header.\n\n" +
                "4. DUAL-CHANNEL MEMORY (RAM) CONFIGURATION:\n" +
                "Open the retention clips on the motherboard's DIMM slots. Align the notch on the RAM stick gold contacts with the key in the slot. Push the module straight down firmly until the clips snap lock automatically. For optimal performance using dual-channel architecture (which doubles memory bus width), install RAM sticks in slots A2 and B2 (often slots 2 and 4 from the CPU).\n\n" +
                "5. MOTHERBOARD MOUNTING & POWER SUPPLY (PSU):\n" +
                "Install the motherboard I/O shield into the back of the case. Align motherboard screw holes with pre-installed brass case standoffs (which prevent electrical shorts against the metal chassis). Secure motherboard using appropriate screws. Install the PSU and run the primary cables: the 24-pin ATX power to the motherboard, the 8-pin EPS power for the CPU, and the PCIe power cables for the graphics card.\n\n" +
                "6. STORAGE DRIVES & FIRST BOOT SETUP:\n" +
                "- M.2 NVMe SSDs: Insert the card into the M.2 slot at a 30-degree angle, press flat, and secure with the tiny retention screw.\n" +
                "- SATA SSD/HDD: Mount in the drive bay; connect a SATA data cable to the motherboard and a SATA power connector from the PSU.\n" +
                "Connect peripherals and the monitor. Power on and press 'Del' or 'F2' to enter BIOS/UEFI. Verify that the CPU temperature is stable, all RAM is detected, and configure the boot priority list to install the OS from a bootable USB drive."));
                
            modules.add(new Module("css_m2", "css", "Local Area Network (LAN) Configuration", 
                "Detailed Local Network Setup, Cabling, and Troubleshooting:\n\n" +
                "1. ETHERNET CABLING PINOUT STANDARDS (RJ-45):\n" +
                "Unshielded Twisted Pair (UTP) cabling is terminated using RJ-45 modular connectors. We follow the TIA/EIA cabling standard. The standard T568B color sequence from Pin 1 to Pin 8 is:\n" +
                "  - Pin 1: Orange-White\n" +
                "  - Pin 2: Orange\n" +
                "  - Pin 3: Green-White\n" +
                "  - Pin 4: Blue\n" +
                "  - Pin 5: Blue-White\n" +
                "  - Pin 6: Green\n" +
                "  - Pin 7: Brown-White\n" +
                "  - Pin 8: Brown\n" +
                "The T568A standard starts with Green-White, Green, Orange-White, and is commonly used in legacy installations or crossover cables.\n\n" +
                "2. CABLE TYPE SELECTION & APPLICATION:\n" +
                "- Straight-Through Cable: Terminated with the same standard (usually T568B) on both ends. Used to connect host devices to network distribution devices (e.g., PC to Switch, Switch to Router).\n" +
                "- Crossover Cable: Terminated with T568A on one end and T568B on the other. Used to connect similar devices directly (e.g., Switch to Switch, PC to PC, Router to Router).\n" +
                "Ensure UTP CAT6 segments do not exceed the 100-meter maximum length limit to prevent signal attenuation.\n\n" +
                "3. IP ADDRESSING & SUBNETTING:\n" +
                "Devices on a network require unique IP addresses to communicate. A standard Class C private network utilizes the IP range 192.168.0.0 to 192.168.255.255 with a default subnet mask of 255.255.255.0 (/24). The subnet mask identifies which portion of the IP address represents the network ID and which represents the host ID.\n\n" +
                "4. COMMAND LINE DIAGNOSTIC TOOLS:\n" +
                "Use the Windows Command Prompt (cmd) to troubleshoot network connectivity faults:\n" +
                "- `ipconfig`: Displays IP address, subnet mask, and default gateway details. Use `ipconfig /all` to see MAC address and DHCP server information.\n" +
                "- `ping [IP/Domain]`: Sends ICMP echo requests to verify network connectivity with a remote node.\n" +
                "- `tracert [IP/Domain]`: Identifies the exact route paths, hop-by-hop routers, and response times to a destination.\n" +
                "- `netstat`: Lists active TCP connections, listening ports, and ethernet statistics."));

            modules.add(new Module("css_m3", "css", "Server Configuration & Management", 
                "Active Directory Administration, Server Roles, and Backup Procedures:\n\n" +
                "1. ACTIVE DIRECTORY DOMAIN SERVICES (AD DS):\n" +
                "AD DS is a directory service that centralizes network resource management (users, computers, groups). Install the Active Directory domain role using Server Manager. Promote the server to a Domain Controller (DC) to create a new domain forest (e.g., company.local). Configure Organizational Units (OUs) to group objects and apply custom Group Policy Objects (GPOs) for security controls.\n\n" +
                "2. DOMAIN NAME SYSTEM (DNS) RESOLUTION:\n" +
                "DNS translates human-friendly domain names into computer-readable IP addresses. In Windows Server, configure:\n" +
                "- Forward Lookup Zones: Maps hostnames to IP addresses (A/AAAA records).\n" +
                "- Reverse Lookup Zones: Maps IP addresses back to hostnames (PTR records).\n" +
                "- Common Records: CNAME (canonical alias), MX (mail server), NS (name server).\n\n" +
                "3. DYNAMIC HOST CONFIGURATION PROTOCOL (DHCP):\n" +
                "DHCP automates client IP assignment. Configure an address scope containing the IP pool, subnet mask, DNS server address, and gateway. Establish DHCP reservations linking specific MAC addresses to fixed IP assignments for devices requiring static IPs (such as network printers).\n\n" +
                "4. FILE PERMISSIONS & NETWORK SHARING:\n" +
                "Configure shared folders on the server. Access control is determined by the intersection of Share Permissions and NTFS Permissions. When combined, the most restrictive permission applies. Avoid using 'Everyone - Full Control' on NTFS settings.\n\n" +
                "5. SYSTEM BACKUP SCHEMES:\n" +
                "- Full Backup: Copies all selected files and marks them as backed up (clears the archive bit).\n" +
                "- Incremental Backup: Copies only files that changed since the last backup of any type. Clears the archive bit. Fastest to back up, slowest to restore.\n" +
                "- Differential Backup: Copies files changed since the last Full backup. Does not clear the archive bit. Cumulative, fast to restore."));

            modules.add(new Module("css_m4", "css", "Network Security & Firewall Configuration", 
                "Securing Wireless Infrastructures, Access Lists, and Hardening:\n\n" +
                "1. WIRELESS SECURITY STANDARDS:\n" +
                "Protect wireless Access Points (WAPs) from unauthorized access:\n" +
                "- WEP (Wired Equivalent Privacy): Obsolete and easily cracked.\n" +
                "- WPA (Wi-Fi Protected Access): Deprecated due to security weaknesses.\n" +
                "- WPA2 (AES): Secure standard using Advanced Encryption Standard.\n" +
                "- WPA3 (SAE): Modern standard offering protection against brute-force dictionary attacks.\n" +
                "Use WPA-Enterprise (802.1X) for organizations to authenticate users via a RADIUS server.\n\n" +
                "2. NETWORK ADDRESS TRANSLATION (NAT) & PORT FORWARDING:\n" +
                "NAT translates private IP addresses (RFC 1918) to a single public IP, shielding local devices from direct internet exposure. Use Port Forwarding (Destination NAT) to direct external traffic targeting a public port to a specific internal device (e.g., routing incoming port 80 requests to a local web server).\n\n" +
                "3. FIREWALL OPERATIONS & CONFIGURATION:\n" +
                "Implement firewalls as the first line of defense. The primary rule is a default-deny policy (block all traffic by default). Create specific Access Control List (ACL) exceptions based on:\n" +
                "- Source and Destination IP addresses.\n" +
                "- Protocols (TCP, UDP, ICMP).\n" +
                "- Destination Port numbers (e.g., Port 443 for HTTPS, Port 22 for SSH).\n\n" +
                "4. SYSTEM HARDENING CHECKS:\n" +
                "Reduce the attack surface on all hosts: disable unused physical network ports, close unused logical service ports, disable guest accounts, enforce strong password complexities, keep firmware and OS security patches up to date, and implement MAC Address Filtering to restrict Wi-Fi association to authorized hardware devices."));

            // --- REAL FBS MODULES ---
            modules.add(new Module("fbs_m1", "fbs", "Fine Dining Table Setting Standards", 
                "Professional Layout Guidelines for a Formal Dining Cover:\n\n" +
                "1. SPACING & SYMMETRY:\n" +
                "All items in the dining cover must be aligned symmetrically. Flatware handles and plates should be placed exactly 1 inch (2.5 cm) from the table edge to prevent accidental displacements as guests sit down.\n\n" +
                "2. CENTERPIECE & CHARGER PLATE:\n" +
                "The service plate (or charger) acts as the underliner for starter courses (soup, salad) and is positioned in the center of the cover. It is removed before the main entree is served.\n\n" +
                "3. FLATWARE CONFIGURATION:\n" +
                "- Left Side (Forks): Placed in order of use from the outside in. The Salad Fork is outermost, with the Dinner Fork placed closest to the plate.\n" +
                "- Right Side (Knives/Spoons): The Dinner Knife is placed closest to the plate, with its cutting edge facing inward toward the charger. The Soup Spoon is placed to the right of the knife. If a seafood appetizer is served, place the Seafood Fork on the far right.\n" +
                "- Dessert Utensils: Placed horizontally above the charger plate. The Dessert Spoon handle points to the right, and the Dessert Fork handle points to the left.\n\n" +
                "4. BREAD & BUTTER PLATE:\n" +
                "Positioned to the upper left of the cover (above the forks). The Butter Spreader is placed diagonally across the B&B plate, with the handle pointing towards the bottom-right and the blade facing down.\n\n" +
                "5. GLASSWARE ARRANGEMENT:\n" +
                "Glassware is placed at the top-right of the cover, above the dinner knife. The Water Goblet is the anchor glass, placed directly above the knife tip. Wine glasses are arranged to its right at a diagonal, in order of service (e.g., white wine glass, then red wine glass)."));

            modules.add(new Module("fbs_m2", "fbs", "Artistic Napkin Folding Techniques", 
                "Step-by-Step Instructions for Classic Event Napkin Folds:\n\n" +
                "1. NAPKIN MATERIAL & SELECTION:\n" +
                "Use high-quality, heavily starched linen or cotton square napkins (20x20 inches). Starch provides the necessary stiffness to hold folds erect. Avoid synthetic polyester napkins as they slide and collapse.\n\n" +
                "2. BISHOP'S HAT (MITRE) FOLD:\n" +
                "- Fold the napkin in half horizontally with open edge at the bottom.\n" +
                "- Fold the top-right corner down diagonally to the center edge.\n" +
                "- Fold the bottom-left corner up diagonally to the center edge.\n" +
                "- Flip the napkin over, folding it in half horizontally. Pull out the under-triangle points.\n" +
                "- Fold the right-hand corner back, and tuck the left corner flap into the right flap pocket. Stand up and tuck the bottom tabs to lock.\n\n" +
                "3. PYRAMID FOLD:\n" +
                "- Fold the napkin diagonally in half to form a triangle with the point facing away from you.\n" +
                "- Fold the bottom-left and bottom-right corners up to meet the top point, creating a diamond.\n" +
                "- Flip the napkin over, keeping the open seam facing away from you.\n" +
                "- Fold the napkin in half horizontally by bringing the bottom point up to the top point.\n" +
                "- Fold the napkin in half vertically along the center seam to stand the pyramid.\n\n" +
                "4. STANDING FAN FOLD:\n" +
                "- Fold the napkin in half horizontally.\n" +
                "- Pleat accordion-style (approx. 1-inch folds) starting from one side, stopping 3 inches from the opposite edge.\n" +
                "- Fold the napkin in half vertically with the pleats on the outside.\n" +
                "- Fold the unfolded corner diagonally down, tucking it into the pleats to create a triangular kickstand. Stand it up and let the pleats flare out."));

            modules.add(new Module("fbs_m3", "fbs", "Service Etiquette & Guest Relations", 
                "Standard Sequence of Service & Complaint Resolution Protocols:\n\n" +
                "1. SEQUENCE OF SERVICE (SSS):\n" +
                "- Welcome and seat the guests within 30 seconds. Pull out chairs and unfold napkins.\n" +
                "- Present menus from the guest's right side. Offer water or pre-dinner drinks.\n" +
                "- Take food orders starting with children and ladies, then gentlemen clockwise. Write down details and repeat orders to ensure accuracy.\n" +
                "- Serve food from the guest's left side. Serve beverages, refill water, and clear soiled plates from the guest's right side.\n" +
                "- Check back within 2 minutes or 2 bites of serving the courses to ensure quality.\n" +
                "- Present the bill in a clean folder from the guest's right side.\n\n" +
                "2. CLEARING PROCEDURES:\n" +
                "Clear plates only after all guests at the table have finished eating. Clear from the right side, stack plates using the two-plate carrying technique, and scrape food residues quietly. Complete crumbing (sweeping bread crumbs off the table with a crumber and plate) before dessert service.\n\n" +
                "3. COMPLAINT RESOLUTION - THE L.A.S.T. METHOD:\n" +
                "- LISTEN: Let the guest explain their issue without interruption. Maintain direct eye contact and open body language.\n" +
                "- APOLOGIZE: Offer a sincere apology on behalf of the establishment. Do not make excuses or blame kitchen staff.\n" +
                "- SOLVE: Propose a quick, realistic solution (e.g., return dish to kitchen for correction, offer a replacement, or void the charge). Confirm the solution with the manager.\n" +
                "- THANK: Thank the guest for bringing the issue to light, showing that the establishment values service quality."));

            modules.add(new Module("fbs_m4", "fbs", "Beverage Service & Wine Pairing Standards", 
                "Wine Etiquette, Glassware Specifications, and Food Affinities:\n\n" +
                "1. WINE PRESENTATION & POURING PROTOCOL:\n" +
                "Present the wine bottle to the host, displaying the label for vintage confirmation. Cut the foil below the lip, wipe the neck, and remove the cork quietly. Pour a 1-ounce tasting sample for the host. Once approved, pour for other guests (clockwise, ladies first), filling the host last. Hold the bottle at the base, and twist slightly when lifting to prevent drips.\n\n" +
                "2. GLASSWARE SELECTION & TEMPERATURES:\n" +
                "- Red Wine: Served in large, round-bowl glasses to allow aeration (oxygen contact releases aromas). Serve at cool room temperature (15-18°C). Fill glass 1/3 to 1/2 full.\n" +
                "- White Wine: Served in smaller, tulip-shaped glasses to keep the wine chilled. Serve cold (8-12°C). Fill glass 1/2 full.\n" +
                "- Champagne/Sparkling: Served in narrow flutes to minimize carbon dioxide escape (preserves bubbles). Serve well-chilled (6-8°C).\n" +
                "- Beer: Served in tall, clean Pilsner glasses or mugs to preserve head retention.\n" +
                "Always handle stemware by the stem or base, never by the bowl, to prevent fingerprints and temperature transfer.\n\n" +
                "3. WINE & FOOD PAIRING BASICS:\n" +
                "- Red Wines (High Tannins): Pair with rich red meats (e.g., beef steaks, lamb chops) because proteins soften the astringent feel of tannins.\n" +
                "- White Wines (High Acidity): Pair with delicate seafood, fish, poultry, or cream-based pasta dishes.\n" +
                "- Sweet/Dessert Wines: Pair with desserts, fruit pastries, or pungent cheeses (blue cheese) to complement flavors."));

            // --- REAL DRIVING MODULES ---
            modules.add(new Module("driving_m1", "driving", "Essential Traffic Rules & Regulations", 
                "Core Traffic Laws, Speed Limits, and Road Safety Regulations:\n\n" +
                "1. RELATED LAWS BEFORE DRIVING:\n" +
                "- RA 4136: Land Transportation and Traffic Code. The fundamental law governing traffic, vehicle registration, and driver licensing in the Philippines.\n" +
                "- RA 10913: Anti-Distracted Driving Act. Prohibits the use of mobile devices and other distracting electronics while driving or stopped at a red light.\n" +
                "- RA 10586: Anti-Drunk and Drugged Driving Act. Penalizes driving under the influence of alcohol, dangerous drugs, and other similar substances.\n" +
                "- RA 8750: Seat Belts Use Act. Mandates the use of seat belts by driver and passengers of private and public motor vehicles.\n" +
                "- RA 8749: Philippine Clean Air Act. Outlines vehicle emission standards to reduce air pollution.\n" +
                "- RA 11229: Child Safety in Motor Vehicles Act. Restricts children from sitting in the front passenger seat and requires child restraint systems.\n\n" +
                "2. SPEED LIMIT REGULATIONS:\n" +
                "- National Highways: Maximum speed limit of 80 km/h on open national highways.\n" +
                "- Expressways/Tollways: Maximum 80-100 km/h for cars, minimum 60 km/h.\n" +
                "- Provincial/City Streets: 40-50 km/h.\n" +
                "- School Zones & Residential Areas: Maximum 15-30 km/h. Drivers must always exercise extreme caution.\n\n" +
                "3. RIGHT-OF-WAY RULES:\n" +
                "- Uncontrolled Intersections: The vehicle that arrived first has right-of-way. If two vehicles arrive at the same time, the vehicle on the left yields to the vehicle on the right.\n" +
                "- Steep Narrow Roads: When two vehicles meet on a steep hill road where they cannot pass, the vehicle going downhill must yield the right-of-way to the vehicle going uphill.\n" +
                "- Left Turns: Vehicles turning left must yield right-of-way to oncoming straight traffic.\n" +
                "- Roundabouts: Vehicles entering the roundabout must yield to traffic already circulating inside.\n\n" +
                "4. PAVEMENT LANE MARKINGS:\n" +
                "- Dashed White Line: Separates lanes of traffic going in the same direction. Lane changing and overtaking are permitted when clear and safe.\n" +
                "- Solid White Line: Discourages lane changing; drivers should maintain their lane unless avoiding a hazard.\n" +
                "- Double Solid Yellow Line: Marks the center of a two-way road. Overtaking and crossing are strictly prohibited for traffic in both directions.\n\n" +
                "5. YELLOW BOX JUNCTIONS:\n" +
                "A yellow box painted with diagonal lines indicates a gridlock prevention zone. Never enter the box junction unless your exit lane is completely clear, even if your traffic light is green."));

            modules.add(new Module("driving_m2", "driving", "Visual Classification of Road Signs", 
                "Categorization of Traffic Road Signs, Signals, and Light Modifications:\n\n" +
                "1. REGULATORY TRAFFIC SIGNS:\n" +
                "Regulatory signs convey laws that drivers MUST obey. They are typically circular with red borders and black symbols on a white background. Notable exceptions include:\n" +
                "- STOP Sign: An octagonal red sign.\n" +
                "- YIELD Sign: An inverted red and white triangle.\n\n" +
                "2. WARNING TRAFFIC SIGNS:\n" +
                "Warning signs alert drivers to upcoming hazards, construction, or changes in road layout. They are diamond-shaped with a yellow background and black symbols (e.g., sharp curves, pedestrian crossings, animal hazards, narrow roads).\n\n" +
                "3. GUIDE & INFORMATION SIGNS:\n" +
                "These signs provide directional assistance, mileage details, and locations of service facilities:\n" +
                "- Route Guide: Green rectangular signs pointing to cities and exits.\n" +
                "- Service Signs: Blue rectangular signs pointing to hospitals, gas stations, or rest stops.\n" +
                "- Cultural/Tourist Signs: Brown signs directing to parks, historic sites, or scenic areas.\n\n" +
                "4. TRAFFIC LIGHT SIGNALS:\n" +
                "- Solid Red: Stop completely before the stop line. No turn allowed unless signed.\n" +
                "- Flashing Red: Treat as a STOP sign. Bring the vehicle to a complete stop, yield to cross traffic, and proceed only when safe.\n" +
                "- Solid Yellow: The light is about to turn red. Prepare to stop unless you are already inside the intersection.\n" +
                "- Flashing Yellow: Slow down, proceed with extreme caution, and check for cross traffic.\n\n" +
                "5. RULES ON THE USE OF LAMPS AND MODIFICATIONS:\n" +
                "- Two (2) Headlamps: Must have one on each side with white or yellowish light. Lighted at least 30 minutes after sunset until 30 minutes before sunrise or whenever weather condition so requires.\n" +
                "- Forward Lights: No red lights shall be visible forward of the vehicle.\n" +
                "- Top Clearance Lamp: Shall not be more than 10 cms from the top edge.\n" +
                "- Tail & Brake Lamps: Tail lamp shall be color red. Brake light shall be bright red.\n" +
                "- Plate Lamp: Shall be color white.\n" +
                "- Excess Load Signal: A red flag of not less than 30cms x 30cms must be used for excess load extending beyond one meter from the rear of the vehicle (red light is required at night).\n\n" +
                "6. COMMON DASHBOARD WARNING LIGHTS:\n" +
                "- Brake Warning Light: Indicates handbrake is engaged or low brake fluid.\n" +
                "- Airbag Warning Light: Points to a malfunction in the supplemental restraint system.\n" +
                "- Door Ajar/Open: Shows that one or more doors are not properly latched.\n" +
                "- Oil Warning Light: Signals low engine oil pressure.\n" +
                "- ABS Caution Light: Alerts to a fault in the Anti-lock Braking System.\n" +
                "- Seat Belt Warning: Reminds occupants to fasten their safety belts.\n" +
                "- Coolant Warning Light: Indicates the engine is overheating.\n" +
                "- Battery Warning Light: Signals a charging system malfunction.\n" +
                "- Hazard Warning Light: Indicates the hazard indicators are activated."));

            modules.add(new Module("driving_m3", "driving", "Vehicle Inspection & BLOWBAGETS", 
                "Standard Pre-Trip Inspection and Walk-Around Maintenance Checklist:\n\n" +
                "Perform the BLOWBAGETS checklist daily before starting the vehicle to ensure mechanical reliability:\n\n" +
                "- B - BRAKES: Test the foot brake pedal resistance. Check fluid level in master cylinder reservoir.\n" +
                "- L - LIGHTS: Test all exterior lights—headlights, indicators, brake lights, reverse, plate, and hazards.\n" +
                "- O - OIL: Check the engine oil level with the dipstick. Clean, reinsert fully, and read between MIN and MAX. Check for leaks.\n" +
                "- W - WATER: Check coolant level in the radiator overflow tank. Never open a hot radiator cap.\n" +
                "- B - BATTERY: Check terminals for corrosion and tight connections.\n" +
                "- A - AIR: Check tire inflation pressure. Worn-out tread can be caused by under/over inflation.\n" +
                "- G - GAS: Ensure sufficient fuel. Check for leaks.\n" +
                "- E - ENGINE: Look for cracked belts, frayed hoses, or fluid leaks (oil, transmission fluid, brake fluid, coolant).\n" +
                "- T - TIRES: Inspect tires for bulges, rim damage, cracked sidewalls, and tread wear. Check alignment (advanced toe-in/toe-out).\n" +
                "- S - SELF: Verify your physical and mental fitness, driver's license, and seatbelt.\n\n" +
                "1. TIRE CODE SPECIFICATIONS:\n" +
                "In a tire code like ST225/75 R 15 95 H:\n" +
                "- Service Type: ST represents Special Trailer (P: Passenger Car, LT: Light Truck, T: Temporary).\n" +
                "- Width: 225 is the tire width in millimeters from sidewall to sidewall.\n" +
                "- Aspect Ratio: 75 is the aspect ratio, indicating the height of the tire or sidewall is 75% of its width.\n" +
                "- Construction: R stands for Radial (D: Diagonal, B: Bias).\n" +
                "- Rim Diameter: 15 is the inner diameter of the tire in inches.\n" +
                "- Load Index: 95 is the load index (e.g., 95 represents a max load of 690 kgs).\n" +
                "- Speed Symbol: H represents the speed rating (e.g., H represents a max speed of 210 kph).\n\n" +
                "2. WALK-AROUND SAFETY CHECKS:\n" +
                "- Lights & Lamps: Check for burned out bulbs or damaged lens covers.\n" +
                "- Underchassis Leaks: Check for engine oil, transmission fluid, brake fluid, or coolant leakages.\n" +
                "- Underneath check: Before boarding, verify there are no pets, toys, resting people, or wheel stoppers under the vehicle.\n" +
                "- Body: Inspect for new scratches, dents, or panel damages.\n\n" +
                "3. PRE-START ENGINE ROUTINE:\n" +
                "1. Adjust rear and side view mirrors.\n" +
                "2. Adjust seat and head restraints (helps prevent whiplash).\n" +
                "3. Clear the windshield and windows of distracting items.\n" +
                "4. Close and lock all doors.\n" +
                "5. Wear seatbelts.\n" +
                "6. Switch 'ON' the ignition by turning the key clockwise.\n" +
                "7. Reach the accelerator, brake, and clutch pedals with your foot to check for comfortable distance.\n" +
                "8. Start the engine. Twist the key clockwise. Do not 'over start'—grinding sound will damage the starter motor.\n\n" +
                "4. CLUTCH START SAFETY RULES:\n" +
                "- Automatic Clutch: Equipped with a neutral safety switch that prevents the starter from engaging unless the shift selector is in either 'P' (Park) or 'N' (Neutral) positions.\n" +
                "- Manual Clutch: Ensure the gear selector is in the NEUTRAL position before starting (check if it moves freely). If starting while in gear, the vehicle will move unexpectedly and stall, potentially damaging the gearbox."));

            modules.add(new Module("driving_m4", "driving", "Defensive Driving & Emergency Procedures", 
                "Advanced Safe Driving Habits, Gear Shifting, Braking and Maneuvering:\n\n" +
                "1. DEFENSIVE DRIVING HABITS:\n" +
                "4. HYDROPLANING RECOVERY:\n" +
                "Hydroplaning occurs when tires lose contact with wet pavement and slide on a thin film of water:\n" +
                "- Do NOT apply the brakes or steer sharply.\n" +
                "- Release the accelerator to let the car slow down naturally.\n" +
                "- Keep the steering wheel straight until you feel the tires regain traction on the road surface."));
            
            saveModulesToPrefs();
        }

        // Load or initialize Questions
        if (prefs.contains("saved_questions")) {
            loadQuestionsFromPrefs();
        } else {
            questions = new ArrayList<>();
            
            // --- 50 REAL CSS QUESTIONS ---
            questions.add(new Question("css_q1", "css_m1", "Which pin marker on a CPU must align with the socket triangle?", null, Arrays.asList("Pin 1 (Gold Triangle)", "Pin 4 (Red Circle)", "Any corner is fine", "Center Pin"), 0));
            questions.add(new Question("css_q2", "css_m1", "How should thermal paste be applied to the CPU?", null, Arrays.asList("Spread it evenly with a finger", "Apply a pea-sized amount in the center", "Coat the entire heatsink fan", "Thermal paste is not needed"), 1));
            questions.add(new Question("css_q3", "css_m2", "What is the correct T568B color standard order?", null, Arrays.asList("Green-white, Green, Orange-white, Blue", "Orange-white, Orange, Green-white, Blue, Blue-white, Green, Brown-white, Brown", "Brown, Brown-white, Green, Blue-white", "Orange, Orange-white, Blue, Blue-white"), 1));
            questions.add(new Question("css_q4", "css_m2", "Which ping command checks connectivity to a server?", null, Arrays.asList("ping [IP Address]", "ipconfig /all", "tracert [IP Address]", "nslookup"), 0));
            questions.add(new Question("css_q5", "css_m3", "What service automatically assigns IP addresses to network clients?", null, Arrays.asList("DNS", "DHCP", "Active Directory", "FTP"), 1));
            questions.add(new Question("css_q6", "css_m3", "What is the primary function of a DNS server?", null, Arrays.asList("Translates domain names to IP addresses", "Assigns dynamic IP addresses", "Protects against malware", "Encrypts web traffic"), 0));
            questions.add(new Question("css_q7", "css_m2", "Which of the T568A and T568B standards starts with a Green-white wire?", null, Arrays.asList("T568B", "T568A", "Both start with green", "Neither starts with green"), 1));
            questions.add(new Question("css_q8", "css_m2", "What command is used in Windows to view active TCP connections and listening ports?", null, Arrays.asList("ping", "ipconfig", "netstat", "tracert"), 2));
            questions.add(new Question("css_q9", "css_m4", "Which security protocol is currently the most secure standard for home Wi-Fi routers?", null, Arrays.asList("WEP", "WPA", "WPA2", "WPA3"), 3));
            questions.add(new Question("css_q10", "css_m1", "Which computer component is known as the brain of the computer?", null, Arrays.asList("RAM", "CPU", "Hard Drive", "Graphics Card"), 1));
            questions.add(new Question("css_q11", "css_m1", "To configure a dual-channel memory layout, which slots should RAM sticks ideally occupy?", null, Arrays.asList("Slots 1 and 2", "Slots 2 and 4", "Slots 3 and 4", "Any random slots"), 1));
            questions.add(new Question("css_q12", "css_m1", "What device protects a computer system from power surges and provides battery backup?", null, Arrays.asList("Surge Protector", "UPS (Uninterruptible Power Supply)", "Step-down Transformer", "Power Supply Unit (PSU)"), 1));
            questions.add(new Question("css_q13", "css_m1", "The main motherboard power connector on modern ATX power supplies has how many pins?", null, Arrays.asList("12-pin", "20-pin", "24-pin", "28-pin"), 2));
            questions.add(new Question("css_q14", "css_m1", "What is the primary purpose of motherboard standoffs?", null, Arrays.asList("To keep the motherboard cool", "To prevent electrical shorting against the PC case", "To hold the graphics card in place", "To absorb mechanical vibrations"), 1));
            questions.add(new Question("css_q15", "css_m1", "At what angle should an M.2 NVMe SSD be inserted into the motherboard slot?", null, Arrays.asList("90 degrees", "45 degrees", "30 degrees", "0 degrees"), 2));
            questions.add(new Question("css_q16", "css_m1", "What does BIOS stand for?", null, Arrays.asList("Basic Integrated Operating System", "Basic Input Output System", "Binary Input Output System", "Board Internal Operating Storage"), 1));
            questions.add(new Question("css_q17", "css_m1", "Which key is commonly pressed to enter the BIOS setup during system startup?", null, Arrays.asList("Delete or F2", "Enter or Spacebar", "F8 or F10", "Shift or Ctrl"), 0));
            questions.add(new Question("css_q18", "css_m1", "What is the primary function of the CMOS battery on the motherboard?", null, Arrays.asList("To power the cooling fans", "To preserve the BIOS configuration settings and system time", "To boot the operating system", "To charge the main battery"), 1));
            questions.add(new Question("css_q19", "css_m1", "What does the POST process stand for in computing?", null, Arrays.asList("Power-On Self-Test", "Primary Output System Test", "Post-Operating System Verification", "Port Output System Transfer"), 0));
            questions.add(new Question("css_q20", "css_m2", "What type of Ethernet cable is used to connect two switches directly together?", null, Arrays.asList("Straight-through Cable", "Crossover Cable", "Coaxial Cable", "Rollover Cable"), 1));
            questions.add(new Question("css_q21", "css_m2", "What type of Ethernet cable is used to connect a PC to a switch?", null, Arrays.asList("Crossover Cable", "Straight-through Cable", "Fiber Optic Cable", "Coaxial Cable"), 1));
            questions.add(new Question("css_q22", "css_m2", "What is the maximum recommended cable segment distance for standard UTP CAT6 copper cabling?", null, Arrays.asList("50 meters", "100 meters", "200 meters", "500 meters"), 1));
            questions.add(new Question("css_q23", "css_m2", "What is the standard subnet mask for a default Class C IP address network?", null, Arrays.asList("255.0.0.0", "255.255.0.0", "255.255.255.0", "255.255.255.255"), 2));
            questions.add(new Question("css_q24", "css_m2", "Which Windows Command Prompt utility displays comprehensive details of all network adapters?", null, Arrays.asList("ipconfig", "ipconfig /all", "ping", "netstat"), 1));
            questions.add(new Question("css_q25", "css_m2", "What command is used to display the exact path and routers that network packets pass through?", null, Arrays.asList("ping", "tracert", "netstat", "ipconfig"), 1));
            questions.add(new Question("css_q26", "css_m2", "How many pins are found in a standard RJ-45 connector?", null, Arrays.asList("4 pins", "6 pins", "8 pins", "10 pins"), 2));
            questions.add(new Question("css_q27", "css_m2", "Which IPv4 address is universally reserved as the local loopback address?", null, Arrays.asList("192.168.1.1", "127.0.0.1", "10.0.0.1", "255.255.255.255"), 1));
            questions.add(new Question("css_q28", "css_m2", "Which tool is used to terminate UTP cable ends onto RJ-45 connectors?", null, Arrays.asList("Wire Stripper", "Crimping Tool", "Punch-Down Tool", "Screwdriver"), 1));
            questions.add(new Question("css_q29", "css_m2", "What tool is best for verifying that electrical signals flow through all pins of an Ethernet cable?", null, Arrays.asList("Multimeter", "LAN Cable Tester", "Tone Generator", "Loopback Plug"), 1));
            questions.add(new Question("css_q30", "css_m3", "Which standard network port is used for unencrypted HTTP web traffic?", null, Arrays.asList("Port 21", "Port 22", "Port 80", "Port 443"), 2));
            questions.add(new Question("css_q31", "css_m3", "Which standard network port is used for secure, encrypted HTTPS web traffic?", null, Arrays.asList("Port 80", "Port 443", "Port 8080", "Port 8443"), 1));
            questions.add(new Question("css_q32", "css_m3", "Which port is used by default for the Domain Name System (DNS)?", null, Arrays.asList("Port 25", "Port 53", "Port 110", "Port 143"), 1));
            questions.add(new Question("css_q33", "css_m3", "What directory service does Microsoft Windows Server use to authenticate domain resources?", null, Arrays.asList("Active Directory", "DNS Server", "IIS Web Server", "DHCP Server"), 0));
            questions.add(new Question("css_q34", "css_m3", "Which server role resolves human-readable domain names to computer-readable IP addresses?", null, Arrays.asList("DHCP Server", "DNS Server", "FTP Server", "VPN Server"), 1));
            questions.add(new Question("css_q35", "css_m3", "Which backup scheme copies all changes made since the last FULL backup was performed?", null, Arrays.asList("Incremental Backup", "Differential Backup", "Daily Backup", "Copy Backup"), 1));
            questions.add(new Question("css_q36", "css_m3", "Which backup scheme copies only changes made since the last backup of ANY type?", null, Arrays.asList("Differential Backup", "Incremental Backup", "Full Backup", "Synthetic Backup"), 1));
            questions.add(new Question("css_q37", "css_m3", "What is the default subnet mask for a Class B network IP address?", null, Arrays.asList("255.0.0.0", "255.255.0.0", "255.255.255.0", "255.255.255.255"), 1));
            questions.add(new Question("css_q38", "css_m3", "Which remote administration tool runs securely over an encrypted SSH connection?", null, Arrays.asList("Telnet", "SSH (Secure Shell)", "FTP", "RDP"), 1));
            questions.add(new Question("css_q39", "css_m3", "Which legacy remote terminal access protocol transmits passwords in cleartext?", null, Arrays.asList("SSH", "Telnet", "SFTP", "HTTPS"), 1));
            questions.add(new Question("css_q40", "css_m4", "Which policy represents the best practice firewall configuration stance?", null, Arrays.asList("Default Allow", "Default Deny", "Dynamic Opening", "No Rules"), 1));
            questions.add(new Question("css_q41", "css_m4", "What type of firewall checks incoming packets based on source/destination IPs and port numbers?", null, Arrays.asList("Packet Filtering Firewall", "Application Gateway", "Stateful Inspection", "Proxy Firewall"), 0));
            questions.add(new Question("css_q42", "css_m4", "What does NAT stand for?", null, Arrays.asList("Network Access Control", "Network Address Translation", "Node Address Transfer", "Network Adapter Technology"), 1));
            questions.add(new Question("css_q43", "css_m4", "Which feature forwards incoming traffic from the internet to a specific device on the LAN?", null, Arrays.asList("DHCP Scope", "Port Forwarding", "DNS Forwarder", "VPN Tunnel"), 1));
            questions.add(new Question("css_q44", "css_m4", "What is an essential host hardening step?", null, Arrays.asList("Leaving guest accounts enabled", "Disabling unused services and closing open ports", "Skipping operating system patches", "Using easy passwords"), 1));
            questions.add(new Question("css_q45", "css_m4", "Which feature limits access to a wireless network based on hardware addresses?", null, Arrays.asList("WPA3 Enterprise", "MAC Address Filtering", "SSID Broadcast Disable", "DHCP Reservation"), 1));
            questions.add(new Question("css_q46", "css_m4", "Which wireless security protocol is obsolete and can be cracked in minutes?", null, Arrays.asList("WEP", "WPA2", "WPA3", "WPA-Enterprise"), 0));
            questions.add(new Question("css_q47", "css_m4", "What software scans network traffic to identify and actively block unauthorized attacks?", null, Arrays.asList("Firewall", "Intrusion Prevention System (IPS)", "Anti-Virus", "Vulnerability Scanner"), 1));
            questions.add(new Question("css_q48", "css_m4", "What does VPN stand for?", null, Arrays.asList("Virtual Public Network", "Virtual Private Network", "Variable Port Network", "Verified Private Node"), 1));
            questions.add(new Question("css_q49", "css_m4", "Which TCP port is designated for Secure Shell (SSH) communication?", null, Arrays.asList("Port 21", "Port 22", "Port 23", "Port 25"), 1));
            questions.add(new Question("css_q50", "css_m1", "What item should a technician wear to ground themselves before handling sensitive components?", null, Arrays.asList("Rubber Gloves", "Anti-Static Wrist Strap", "Leather Boots", "Wool Sweater"), 1));

            // --- 50 REAL FBS QUESTIONS ---
            questions.add(new Question("fbs_q1", "fbs_m1", "Where is the dinner plate placed in a formal table cover?", null, Arrays.asList("To the left of the forks", "Directly in the center, 1 inch from table edge", "Above the soup spoon", "Next to the bread plate"), 1));
            questions.add(new Question("fbs_q2", "fbs_m1", "Where is the water goblet placed on the table?", null, Arrays.asList("To the left of the forks", "Directly above the dinner knife", "In the center of the plate", "Underneath the napkin"), 1));
            questions.add(new Question("fbs_q3", "fbs_m2", "Which napkin fold is shaped like a mitre?", null, Arrays.asList("Bishop's Hat", "Pyramid", "Standing Fan", "Rosebud"), 0));
            questions.add(new Question("fbs_q4", "fbs_m3", "On which side of the guest should food be served?", null, Arrays.asList("From the left side", "From the right side", "Directly from the front", "It does not matter"), 0));
            questions.add(new Question("fbs_q5", "fbs_m3", "What does the 'L' stand for in the LAST method for handling complaints?", null, Arrays.asList("Leave the table", "Listen carefully", "Laugh politely", "Log the complaint"), 1));
            questions.add(new Question("fbs_q6", "fbs_m4", "Which glass is typically used to serve champagne?", null, Arrays.asList("Water Goblet", "Champagne Flute", "Highball Glass", "Pint Glass"), 1));
            questions.add(new Question("fbs_q7", "fbs_m4", "What is the general pairing rule for white wine?", null, Arrays.asList("Serve with red beef steaks", "Serve with fish and poultry", "Serve only with desserts", "Serve with highly spicy food"), 1));
            questions.add(new Question("fbs_q8", "fbs_m4", "From which side of the guest should beverages be poured?", null, Arrays.asList("From the left side", "From the right side", "Directly from the front", "Any side is fine"), 1));
            questions.add(new Question("fbs_q9", "fbs_m3", "What is the primary purpose of 'crumbing' the table?", null, Arrays.asList("Polishing the silverware", "Removing bread crumbs before dessert service", "Refilling water glasses", "Presenting the menu"), 1));
            questions.add(new Question("fbs_q10", "fbs_m1", "Which fork is placed furthest to the left in a standard formal cover?", null, Arrays.asList("Dinner Fork", "Salad/Appetizer Fork", "Dessert Fork", "Seafood Fork"), 1));
            questions.add(new Question("fbs_q11", "fbs_m1", "Which direction should the cutting edge of the dinner knife face?", null, Arrays.asList("Facing outward to the right", "Facing inward toward the plate", "Facing up towards the glasses", "It does not matter"), 1));
            questions.add(new Question("fbs_q12", "fbs_m1", "How should the butter spreader be positioned on the bread and butter plate?", null, Arrays.asList("Lying vertically on the table", "Diagonally across the plate with handle pointing bottom-right", "Balanced on the edge of the dinner plate", "Tucked under the napkin"), 1));
            questions.add(new Question("fbs_q13", "fbs_m1", "Which utensil is placed to the immediate right of the dinner knife in standard setups?", null, Arrays.asList("Salad Knife", "Soup Spoon", "Dessert Spoon", "Oyster Fork"), 1));
            questions.add(new Question("fbs_q14", "fbs_m1", "Where is the bread and butter plate situated in relation to the main plate?", null, Arrays.asList("To the bottom right", "To the upper left, above the forks", "Above the water goblet", "Directly in the center"), 1));
            questions.add(new Question("fbs_q15", "fbs_m1", "Where are dessert utensils located in a classic table setting?", null, Arrays.asList("To the left of the forks", "Directly above the dinner plate", "To the right of the spoons", "Tucked inside the water goblet"), 1));
            questions.add(new Question("fbs_q16", "fbs_m1", "In standard covers, how far should the base of all flatware be from the table edge?", null, Arrays.asList("0.5 inch", "1 inch", "2 inches", "3 inches"), 1));
            questions.add(new Question("fbs_q17", "fbs_m1", "When setting multiple wine glasses, which glass is placed closest to the guest?", null, Arrays.asList("Red Wine Glass", "White Wine Glass", "Champagne Flute", "Sherry Glass"), 1));
            questions.add(new Question("fbs_q18", "fbs_m1", "What is the primary function of a charger or service plate?", null, Arrays.asList("To serve main courses", "To act as an underliner for first courses and keep the tablecloth clean", "To serve bread and butter", "To hold waste materials"), 1));
            questions.add(new Question("fbs_q19", "fbs_m1", "Where should the coffee cup and saucer be set in a formal lunch cover?", null, Arrays.asList("To the left of the forks", "To the right of the spoons/knives", "Directly above the dinner plate", "Below the bread plate"), 1));
            questions.add(new Question("fbs_q20", "fbs_m2", "Which napkin fold is pleated accordion-style and stands up using a rear kickstand fold?", null, Arrays.asList("Rosebud Fold", "Standing Fan", "Pyramid Fold", "Bird of Paradise"), 1));
            questions.add(new Question("fbs_q21", "fbs_m2", "Which napkin fold features folding corners to form a tall triangular cone shape?", null, Arrays.asList("Bishop's Hat", "Pyramid Fold", "Candle Fold", "Crown Fold"), 1));
            questions.add(new Question("fbs_q22", "fbs_m2", "Which napkin fold requires rolling corners inward to resemble a blossoming flower?", null, Arrays.asList("Pyramid", "Rosebud Fold", "Standing Fan", "Sail Fold"), 1));
            questions.add(new Question("fbs_q23", "fbs_m2", "What napkin material is highly recommended for complex, high-standing napkin art?", null, Arrays.asList("Satin", "Stiff Linen or Cotton", "Polyester", "Paper"), 1));
            questions.add(new Question("fbs_q24", "fbs_m2", "What is the standard measurement for a formal dinner napkin?", null, Arrays.asList("12 x 12 inches", "20 x 20 inches", "16 x 16 inches", "24 x 24 inches"), 1));
            questions.add(new Question("fbs_q25", "fbs_m2", "Which napkin fold stands tall and represents a royal crown with three peaks?", null, Arrays.asList("Bishop's Hat", "Triple Scepter Fold", "Pyramid Fold", "Lotus Fold"), 1));
            questions.add(new Question("fbs_q26", "fbs_m3", "In what order should menus be presented to guests at a table?", null, Arrays.asList("Gentlemen first, then ladies", "Ladies first, then gentlemen", "Host first, then children", "Random order"), 1));
            questions.add(new Question("fbs_q27", "fbs_m3", "During order taking, which guest should the server take the order from first?", null, Arrays.asList("The male host", "Ladies and children first", "The guest sitting closest to the door", "The oldest gentleman"), 1));
            questions.add(new Question("fbs_q28", "fbs_m3", "From which side of the guest should soiled plates be cleared?", null, Arrays.asList("From the left side", "From the right side", "Directly from the front", "Either side is fine"), 1));
            questions.add(new Question("fbs_q29", "fbs_m3", "What does the 'A' represent in the LAST complaint resolution methodology?", null, Arrays.asList("Agree with the client", "Apologize sincerely", "Act quickly", "Argue your case"), 1));
            questions.add(new Question("fbs_q30", "fbs_m3", "What does the 'S' stand for in the LAST service recovery method?", null, Arrays.asList("Sympathize with customer", "Solve the problem immediately", "Send manager", "Speak softly"), 1));
            questions.add(new Question("fbs_q31", "fbs_m3", "What is the final step 'T' in the LAST method for handling complaints?", null, Arrays.asList("Tell the kitchen", "Thank the guest", "Terminate the bill", "Take notes"), 1));
            questions.add(new Question("fbs_q32", "fbs_m3", "What is the ideal temperature range for serving full-bodied red wines?", null, Arrays.asList("Chilled (4-7°C)", "Cool Room Temperature (15-18°C)", "Warm (22-24°C)", "Iced (-2°C)"), 1));
            questions.add(new Question("fbs_q33", "fbs_m3", "What is the ideal serving temperature for light white wines?", null, Arrays.asList("Room Temperature (18-20°C)", "Chilled (8-12°C)", "Frozen (0-2°C)", "Boiling"), 1));
            questions.add(new Question("fbs_q34", "fbs_m3", "When pouring water from a pitcher, what should the server hold in their other hand?", null, Arrays.asList("A spare glass", "A clean service cloth (waiter's cloth) to catch drips", "The menu booklet", "Nothing"), 1));
            questions.add(new Question("fbs_q35", "fbs_m3", "How long after serving the main course should a waiter check back with the guest?", null, Arrays.asList("15 minutes", "After 2 minutes or 2 bites", "Only when clearing the table", "Never, unless called"), 1));
            questions.add(new Question("fbs_q36", "fbs_m3", "When clearing a table, what is the rule regarding the timing of clearing?", null, Arrays.asList("Clear plates one by one as guests finish", "Clear all plates only after all guests have finished eating", "Clear only the host's plate first", "Clear before they finish"), 1));
            questions.add(new Question("fbs_q37", "fbs_m3", "From which side of the guest should the bill be presented?", null, Arrays.asList("From the left side", "From the right side", "Tossed on the plate", "Under the water glass"), 1));
            questions.add(new Question("fbs_q38", "fbs_m4", "Why is a red wine glass designed with a wider and rounder bowl?", null, Arrays.asList("To look more expensive", "To allow aeration and release wine aromas", "To hold larger portions", "To keep it chilled"), 1));
            questions.add(new Question("fbs_q39", "fbs_m4", "Which food item is best paired with a full-bodied Cabernet Sauvignon?", null, Arrays.asList("Raw oysters", "Rich red meat (e.g., grilled ribeye steak)", "Lemon tart pastry", "Fresh fruit salad"), 1));
            questions.add(new Question("fbs_q40", "fbs_m4", "Which food pairing is ideal for a chilled Chardonnay?", null, Arrays.asList("Spicy beef chili", "Light poultry or cream-sauced seafood", "Dark chocolate mousse", "Roast venison"), 1));
            questions.add(new Question("fbs_q41", "fbs_m4", "What type of food is best complemented by a sweet dessert wine or Port?", null, Arrays.asList("Ribeye steak", "Sweet pastries, cheeses, or fruit tarts", "Spicy chicken wings", "Barbecue ribs"), 1));
            questions.add(new Question("fbs_q42", "fbs_m4", "What type of glass has tall, straight, or slightly tapered walls to serve pilsner beers?", null, Arrays.asList("Mug", "Pilsner Glass", "Tulip Glass", "Snifter"), 1));
            questions.add(new Question("fbs_q43", "fbs_m4", "Where should a server hold a wine glass when presenting and serving it?", null, Arrays.asList("By the rim of the glass", "By the stem or base", "By the bowl", "With two hands on the bowl"), 1));
            questions.add(new Question("fbs_q44", "fbs_m4", "What action should a waiter perform at the end of pouring a glass of wine?", null, Arrays.asList("Slam the bottle down", "Give the bottle a slight twist and lift to prevent drips", "Blow on the spout", "Wipe the glass rim with their finger"), 1));
            questions.add(new Question("fbs_q45", "fbs_m4", "What is the recommended fill level for serving a red wine in a standard wine glass?", null, Arrays.asList("Filled to the brim", "Approximately 1/3 to 1/2 full", "Exactly 3/4 full", "Just a splash"), 1));
            questions.add(new Question("fbs_q46", "fbs_m4", "What is the recommended fill level for white wine in a glass?", null, Arrays.asList("1/4 full", "Approximately 1/2 full", "Filled completely to the top", "1/10 full"), 1));
            questions.add(new Question("fbs_q47", "fbs_m4", "What is the ideal service temperature range for champagne and sparkling wines?", null, Arrays.asList("Room Temperature (18°C)", "Well-chilled (6-8°C)", "Ice-cold (0°C)", "Warm (25°C)"), 1));
            questions.add(new Question("fbs_q48", "fbs_m4", "What is the standard volume of a commercial wine bottle?", null, Arrays.asList("375 ml", "750 ml", "1000 ml", "1500 ml"), 1));
            questions.add(new Question("fbs_q49", "fbs_m4", "What is the primary reason for decanting an older vintage red wine?", null, Arrays.asList("To cool it down quickly", "To separate the liquid from sediment and allow aeration", "To increase its alcohol volume", "To make it bubbly"), 1));
            questions.add(new Question("fbs_q50", "fbs_m1", "Which style of table layout sets up only the utensils required for the customer's specific order?", null, Arrays.asList("Table d'Hote Cover", "A la Carte Cover", "Formal Banquet Cover", "Buffet Setting"), 1));

            // --- 50 REAL DRIVING QUESTIONS ---
            questions.add(new Question("driving_q1", "driving_m1", "What does a double solid yellow line in the center of the road indicate?", null, Arrays.asList("Overtaking is allowed on both sides", "Overtaking is strictly prohibited for both directions", "It is a one-way street", "You can park your car here"), 1));
            questions.add(new Question("driving_q2", "driving_m1", "When two vehicles arrive at an uncontrolled intersection at the same time, who has the right-of-way?", null, Arrays.asList("The vehicle on the left", "The vehicle on the right", "The faster vehicle", "The larger vehicle"), 1));
            questions.add(new Question("driving_q3", "driving_m2", "What shape is a Stop sign?", null, Arrays.asList("Circular", "Triangle", "Octagon", "Diamond"), 2));
            questions.add(new Question("driving_q4", "driving_m2", "What type of traffic sign is an inverted red triangle?", null, Arrays.asList("Regulatory (Yield)", "Warning (Curve ahead)", "Information (Hospital)", "Guide (Exit)"), 0));
            questions.add(new Question("driving_q5", "driving_m3", "What does the letter 'O' stand for in the BLOWBAGETS checklist?", null, Arrays.asList("Odometer", "Oil", "Overheating", "Obstacles"), 1));
            questions.add(new Question("driving_q6", "driving_m4", "What is the recommended safe following distance under normal dry conditions?", null, Arrays.asList("1-second rule", "2-second rule", "5-second rule", "10-second rule"), 1));
            questions.add(new Question("driving_q7", "driving_m4", "What should you do if your car begins to hydroplane on a wet road?", null, Arrays.asList("Slam on the brakes", "Steer sharply to the side", "Ease off the accelerator and keep steering straight", "Accelerate to gain traction"), 2));
            questions.add(new Question("driving_q8", "driving_m1", "What is the meaning of a flashing red traffic light?", null, Arrays.asList("Slow down and proceed with caution", "Stop completely, yield right of way, and proceed when safe", "Overtake is permitted", "Road is closed ahead"), 1));
            questions.add(new Question("driving_q9", "driving_m1", "What is the maximum speed limit for cars on open national highways?", null, Arrays.asList("40 km/h", "60 km/h", "80 km/h", "100 km/h"), 2));
            questions.add(new Question("driving_q10", "driving_m3", "What does the 'W' stand for in the BLOWBAGETS checklist?", null, Arrays.asList("Windshield", "Water (Coolant)", "Wiper Blades", "Wheel alignment"), 1));
            questions.add(new Question("driving_q11", "driving_m1", "What does a dashed white lane marking indicate?", null, Arrays.asList("Lane change is prohibited", "Lane change and overtaking are permitted when safe", "One-way traffic only", "Parking zone"), 1));
            questions.add(new Question("driving_q12", "driving_m1", "What is the rule when approaching a yellow box junction at an intersection?", null, Arrays.asList("Speed up to beat the red light", "Do not enter the box unless your exit lane is clear", "Stop inside the box to wait for signals", "Overtake other cars"), 1));
            questions.add(new Question("driving_q13", "driving_m1", "What is the standard speed limit for motor vehicles in school zones?", null, Arrays.asList("15 km/h", "30 km/h", "50 km/h", "60 km/h"), 1));
            questions.add(new Question("driving_q14", "driving_m1", "What does a solid white lane line on the road mean?", null, Arrays.asList("Overtaking is allowed", "Lane changing is discouraged; maintain your lane", "It represents a pedestrian crosswalk", "Parking is allowed"), 1));
            questions.add(new Question("driving_q15", "driving_m4", "What does the acronym 'TLSL' stand for when turning or changing lanes?", null, Arrays.asList("Turn, Look, Stop, Left", "Think, Look, Signal, Look again", "Traffic, Lights, Signals, Lanes", "Throttle, Look, Shift, Lock"), 1));
            questions.add(new Question("driving_q16", "driving_m1", "What is the correct sequence of traffic light colors from top to bottom?", null, Arrays.asList("Green, Yellow, Red", "Red, Yellow, Green", "Yellow, Red, Green", "Red, Green, Yellow"), 1));
            questions.add(new Question("driving_q17", "driving_m1", "What should you do when approaching a flashing yellow traffic light?", null, Arrays.asList("Stop completely and wait", "Slow down and proceed with caution", "Speed up to cross quickly", "Ignore it"), 1));
            questions.add(new Question("driving_q18", "driving_m1", "What do double solid white lines separating traffic lanes mean?", null, Arrays.asList("Lane changing is permitted with caution", "Lane changing is strictly prohibited", "It is a parking zone border", "Motorcycle lane"), 1));
            questions.add(new Question("driving_q19", "driving_m1", "What must a driver do when approaching a pedestrian crosswalk with pedestrians waiting?", null, Arrays.asList("Honk and drive past", "Stop completely and yield the right-of-way", "Slow down slightly and weave through", "Accelerate"), 1));
            questions.add(new Question("driving_q20", "driving_m2", "What are the general colors and shape of road warning signs?", null, Arrays.asList("Circular with red border", "Diamond-shaped with yellow background and black symbols", "Rectangular and green", "Octagonal and red"), 1));
            questions.add(new Question("driving_q21", "driving_m2", "What is the primary function of regulatory traffic signs?", null, Arrays.asList("To give tourist directions", "To convey laws and rules that drivers MUST obey", "To warning about road conditions", "To indicate services ahead"), 1));
            questions.add(new Question("driving_q22", "driving_m2", "What color is typically used for highway information and guide signs?", null, Arrays.asList("Blue", "Green", "Yellow", "Brown"), 1));
            questions.add(new Question("driving_q23", "driving_m2", "What color is designated for service signs pointing to hospitals or gas stations?", null, Arrays.asList("Green", "Blue", "Brown", "Orange"), 1));
            questions.add(new Question("driving_q24", "driving_m2", "What color is used on guide signs pointing to historical sites or parks?", null, Arrays.asList("Green", "Brown", "Blue", "Yellow"), 1));
            questions.add(new Question("driving_q25", "driving_m2", "What sign shape represents a No Overtaking Zone?", null, Arrays.asList("Triangle pointing down", "Pennant shape (sideways triangle)", "Diamond shape", "Octagon"), 1));
            questions.add(new Question("driving_q26", "driving_m2", "What sign shape represents a railroad crossing intersection?", null, Arrays.asList("Shield", "Crossbuck (X-shape)", "Circle", "Pentagon"), 1));
            questions.add(new Question("driving_q27", "driving_m3", "What does the first 'B' stand for in the BLOWBAGETS walk-around check?", null, Arrays.asList("Battery", "Brakes", "Belts", "Body"), 1));
            questions.add(new Question("driving_q28", "driving_m3", "What does the 'L' stand for in the BLOWBAGETS check?", null, Arrays.asList("License", "Lights", "Locks", "Lube"), 1));
            questions.add(new Question("driving_q29", "driving_m3", "What does the second 'B' represent in the BLOWBAGETS list?", null, Arrays.asList("Bumper", "Battery", "Brakes", "Backup system"), 1));
            questions.add(new Question("driving_q30", "driving_m3", "What does 'A' stand for in the BLOWBAGETS preventive check?", null, Arrays.asList("Alternator", "Air (Tire pressure)", "Alignment", "Audio"), 1));
            questions.add(new Question("driving_q31", "driving_m3", "What does the 'G' stand for in the BLOWBAGETS vehicle inspection?", null, Arrays.asList("Gears", "Gas (Fuel level)", "Gaskets", "Glass cleanliness"), 1));
            questions.add(new Question("driving_q32", "driving_m3", "What does the 'E' stand for in the BLOWBAGETS vehicle inspection?", null, Arrays.asList("Electricals", "Engine condition", "Exhaust", "Emergency brake"), 1));
            questions.add(new Question("driving_q33", "driving_m3", "What does the 'T' represent in the BLOWBAGETS walk-around?", null, Arrays.asList("Transmission", "Tires (Treads and wear)", "Tools", "Temperature"), 1));
            questions.add(new Question("driving_q34", "driving_m3", "What is the final letter 'S' in the BLOWBAGETS check representing?", null, Arrays.asList("Suspension", "Self (Physical and mental fitness)", "Safety belts", "Spare tire"), 1));
            questions.add(new Question("driving_q35", "driving_m3", "In the tire code specification 'ST225/75 R 15', what does the number '75' represent?", null, Arrays.asList("The rim diameter in inches", "The height of the tire or aspect ratio of the sidewall", "The tire width in millimeters", "The maximum speed rating"), 1));
            questions.add(new Question("driving_q36", "driving_m3", "What may happen if you keep the key in the starting position when the engine is already running ('over starting')?", null, Arrays.asList("It will charge the battery faster", "A grinding sound will occur which may damage the starter motor", "It will clean the spark plugs", "It increases fuel efficiency"), 1));
            questions.add(new Question("driving_q37", "driving_m3", "When parallel parking, when should you begin to straighten out the steering wheel?", null, Arrays.asList("Immediately after putting the car in reverse", "When your steering wheel is even with the front vehicle's rear bumper", "Only after touching the rear curb", "When your front bumper is aligned with the street"), 1));
            questions.add(new Question("driving_q38", "driving_m3", "What is the main objective when parking uphill or downhill curb?", null, Arrays.asList("To park as close to the curb as possible to avoid tickets", "To ensure the vehicle will not move to the center of the road in case of brake or gear malfunction", "To conserve fuel by leaving the car in neutral", "To make it easier for other drivers to see your car"), 1));
            questions.add(new Question("driving_q39", "driving_m4", "What safe following distance should be maintained in heavy rain or wet conditions?", null, Arrays.asList("2-second rule", "4-second rule", "6-second rule", "1-second rule"), 1));
            questions.add(new Question("driving_q40", "driving_m4", "How many seconds ahead of the vehicle should a defensive driver constantly scan?", null, Arrays.asList("2-4 seconds", "12-15 seconds", "30-40 seconds", "60 seconds"), 1));
            questions.add(new Question("driving_q41", "driving_m4", "How frequently should a driver check their rearview and side mirrors when driving?", null, Arrays.asList("Once an hour", "Every 5 to 8 seconds", "Only when changing lanes", "Every 2 minutes"), 1));
            questions.add(new Question("driving_q42", "driving_m4", "What is the first mechanical emergency step if your brakes suddenly fail?", null, Arrays.asList("Turn off the engine", "Pump the brake pedal rapidly to rebuild hydraulic pressure", "Slam the handbrake immediately", "Shift to neutral"), 1));
            questions.add(new Question("driving_q43", "driving_m4", "What should you do first during a high-speed tire blowout?", null, Arrays.asList("Slam on the brakes immediately", "Maintain a firm grip on the steering wheel and ease off the accelerator", "Turn off the ignition key", "Steer towards the shoulder quickly"), 1));
            questions.add(new Question("driving_q44", "driving_m4", "When steering straight backwards (reversing), where should the driver place their left hand?", null, Arrays.asList("At the 9 o'clock position", "At the 12 o'clock position (top of the wheel)", "At the 6 o'clock position", "At the 3 o'clock position"), 1));
            questions.add(new Question("driving_q45", "driving_m4", "When backing up (reversing) to the left, which direction should you turn the steering wheel?", null, Arrays.asList("Turn the wheel to the right", "Turn the wheel to the left", "Keep the wheel straight", "Turn the wheel in the opposite direction"), 1));
            questions.add(new Question("driving_q46", "driving_m4", "According to rules on use of lamps, when must headlights be lighted?", null, Arrays.asList("Only during heavy downpours", "From midnight until sunrise", "At least 30 minutes after sunset until 30 minutes before sunrise", "Only when driving on highways without street lights"), 2));
            questions.add(new Question("driving_q47", "driving_m4", "What device in vehicles with an automatic clutch prevents the engine from starting when it is in gear?", null, Arrays.asList("A spark ignition inhibitor", "A neutral safety switch", "A clutch interlock valve", "An electronic throttle sensor"), 1));
            questions.add(new Question("driving_q48", "driving_m4", "How must a driver check their blind spots before making a lane change?", null, Arrays.asList("Look only in the rearview mirror", "Turn their head and look over their shoulder in the desired direction", "Rely entirely on the side mirror", "Honk and change lanes"), 1));
            questions.add(new Question("driving_q49", "driving_m4", "What warning device is required for carrying an excess load extending beyond one meter from the rear of the vehicle?", null, Arrays.asList("A warning hazard triangle", "A red flag of not less than 30cm x 30cm (and red light at night)", "A yellow warning beacon", "A flashing LED strobe bar"), 1));
            questions.add(new Question("driving_q50", "driving_m1", "When two vehicles meet on a narrow, steep hill road, which vehicle has the right-of-way?", null, Arrays.asList("The vehicle going downhill", "The vehicle going uphill", "The larger vehicle", "The faster vehicle"), 1));

            saveQuestionsToPrefs();
        }

        // Load or initialize Users
        if (prefs.contains("saved_users")) {
            loadUsersFromPrefs();
        } else {
            users = new ArrayList<>();
            users.add(new User("admin", "admin123", "admin"));
            users.add(new User("admin@innoteach.com", "123456", "admin"));
            users.add(new User("student", "student123", "student"));
            users.add(new User("test@innoteach.com", "123456", "student"));
            users.add(new User("John Doe", "student123", "student"));
            users.add(new User("Jane Smith", "student123", "student"));
            saveUsersToPrefs();
        }
    }

    private void saveCoursesToPrefs() {
        try {
            JSONArray arr = new JSONArray();
            for (Course c : courses) {
                JSONObject obj = new JSONObject();
                obj.put("id", c.getId());
                obj.put("title", c.getTitle());
                obj.put("description", c.getDescription());
                obj.put("iconResId", c.getIconResId());
                arr.put(obj);
            }
            prefs.edit().putString("saved_courses", arr.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadCoursesFromPrefs() {
        courses = new ArrayList<>();
        String json = prefs.getString("saved_courses", null);
        if (json != null) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    courses.add(new Course(
                        obj.getString("id"),
                        obj.getString("title"),
                        obj.getString("description"),
                        obj.getInt("iconResId")
                    ));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void saveModulesToPrefs() {
        try {
            JSONArray arr = new JSONArray();
            for (Module m : modules) {
                JSONObject obj = new JSONObject();
                obj.put("id", m.getId());
                obj.put("courseId", m.getCourseId());
                obj.put("title", m.getTitle());
                obj.put("content", m.getContent());
                arr.put(obj);
            }
            prefs.edit().putString("saved_modules", arr.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadModulesFromPrefs() {
        modules = new ArrayList<>();
        String json = prefs.getString("saved_modules", null);
        if (json != null) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    modules.add(new Module(
                        obj.getString("id"),
                        obj.getString("courseId"),
                        obj.getString("title"),
                        obj.getString("content")
                    ));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void saveQuestionsToPrefs() {
        try {
            JSONArray arr = new JSONArray();
            for (Question q : questions) {
                JSONObject obj = new JSONObject();
                obj.put("id", q.getId());
                obj.put("moduleId", q.getModuleId());
                obj.put("text", q.getText());
                obj.put("imageUrl", q.getImageUrl() != null ? q.getImageUrl() : JSONObject.NULL);
                
                JSONArray opts = new JSONArray();
                for (String opt : q.getOptions()) {
                    opts.put(opt);
                }
                obj.put("options", opts);
                obj.put("correctAnswerIndex", q.getCorrectAnswerIndex());
                arr.put(obj);
            }
            prefs.edit().putString("saved_questions", arr.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadQuestionsFromPrefs() {
        questions = new ArrayList<>();
        String json = prefs.getString("saved_questions", null);
        if (json != null) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    JSONArray optsArr = obj.getJSONArray("options");
                    List<String> options = new ArrayList<>();
                    for (int j = 0; j < optsArr.length(); j++) {
                        options.add(optsArr.getString(j));
                    }
                    String imgUrl = obj.isNull("imageUrl") ? null : obj.getString("imageUrl");
                    questions.add(new Question(
                        obj.getString("id"),
                        obj.getString("moduleId"),
                        obj.getString("text"),
                        imgUrl,
                        options,
                        obj.getInt("correctAnswerIndex")
                    ));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void saveUsersToPrefs() {
        try {
            JSONArray arr = new JSONArray();
            for (User u : users) {
                JSONObject obj = new JSONObject();
                obj.put("username", u.getUsername());
                obj.put("password", u.getPassword());
                obj.put("role", u.getRole());
                arr.put(obj);
            }
            prefs.edit().putString("saved_users", arr.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadUsersFromPrefs() {
        users = new ArrayList<>();
        String json = prefs.getString("saved_users", null);
        if (json != null) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    users.add(new User(
                        obj.getString("username"),
                        obj.getString("password"),
                        obj.getString("role")
                    ));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void saveAllToPrefs() {
        saveCoursesToPrefs();
        saveModulesToPrefs();
        saveQuestionsToPrefs();
        saveUsersToPrefs();
    }

    public List<User> getStudents() {
        List<User> students = new ArrayList<>();
        for (User u : users) {
            if ("student".equals(u.getRole())) {
                students.add(u);
            }
        }
        return students;
    }

    public List<User> getAllUsers() {
        return users;
    }

    private void checkSavedUser() {
        String username = prefs.getString("current_username", null);
        String role = prefs.getString("current_role", null);
        if (username != null && role != null) {
            currentUser = new User(username, "", role);
        }
    }

    public boolean login(String usernameOrEmail, String password) {
        return login(usernameOrEmail, password, null);
    }

    public boolean login(String usernameOrEmail, String password, String expectedRole) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(usernameOrEmail.trim()) && u.getPassword().equals(password)) {
                if (expectedRole != null && !u.getRole().equalsIgnoreCase(expectedRole)) {
                    continue;
                }
                currentUser = u;
                prefs.edit().putString("current_username", u.getUsername())
                        .putString("current_role", u.getRole())
                        .apply();
                return true;
            }
        }
        return false;
    }

    public void register(String email, String password) {
        register(email, password, "student");
    }

    public void register(String email, String password, String role) {
        User newUser = new User(email, password, role);
        users.add(newUser);
        saveUsersToPrefs();
        if (mDatabase != null) {
            mDatabase.child("users").child(sanitizeEmailKey(email)).setValue(newUser);
        }
    }

    public void logout() {
        currentUser = null;
        prefs.edit().remove("current_username").remove("current_role").apply();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public List<Course> getCourses() { return courses; }
    
    public void addCourse(Course course) {
        // Avoid duplicates
        for (Course c : courses) {
            if (c.getId().equalsIgnoreCase(course.getId())) return;
        }
        courses.add(course);
        saveCoursesToPrefs();
        if (mDatabase != null) {
            mDatabase.child("courses").child(course.getId()).setValue(course);
        }
    }

    public void updateCourse(String id, String newTitle, String newDescription) {
        for (Course c : courses) {
            if (c.getId().equalsIgnoreCase(id.trim())) {
                c.setTitle(newTitle);
                c.setDescription(newDescription);
                saveCoursesToPrefs();
                if (mDatabase != null) {
                    mDatabase.child("courses").child(id.trim()).setValue(c);
                }
                break;
            }
        }
    }

    public void updateModule(String id, String newTitle, String newContent) {
        for (Module m : modules) {
            if (m.getId().equalsIgnoreCase(id.trim())) {
                m.setTitle(newTitle);
                m.setContent(newContent);
                saveModulesToPrefs();
                if (mDatabase != null) {
                    mDatabase.child("modules").child(id.trim()).setValue(m);
                }
                break;
            }
        }
    }

    public void updateQuestion(String id, String newText, List<String> newOptions, int newCorrectAnswerIndex) {
        for (Question q : questions) {
            if (q.getId().equalsIgnoreCase(id.trim())) {
                q.setText(newText);
                q.setOptions(newOptions);
                q.setCorrectAnswerIndex(newCorrectAnswerIndex);
                saveQuestionsToPrefs();
                if (mDatabase != null) {
                    mDatabase.child("questions").child(id.trim()).setValue(q);
                }
                break;
            }
        }
    }

    public void deleteCourse(String id) {
        Course found = null;
        for (Course c : courses) {
            if (c.getId().equalsIgnoreCase(id)) {
                found = c;
                break;
            }
        }
        if (found != null) {
            courses.remove(found);
            saveCoursesToPrefs();
            if (mDatabase != null) {
                mDatabase.child("courses").child(id).removeValue();
            }
            
            // Delete child modules
            List<Module> toDelete = new ArrayList<>();
            for (Module m : modules) {
                if (m.getCourseId().equalsIgnoreCase(id)) {
                    toDelete.add(m);
                }
            }
            for (Module m : toDelete) {
                deleteModule(m.getId());
            }
        }
    }

    public List<Module> getModulesByCourse(String courseId) {
        List<Module> result = new ArrayList<>();
        for (Module m : modules) {
            if (m.getCourseId().equalsIgnoreCase(courseId.trim())) result.add(m);
        }
        return result;
    }
    
    public void addModule(Module module) {
        // Avoid duplicates
        for (Module m : modules) {
            if (m.getId().equalsIgnoreCase(module.getId())) return;
        }
        modules.add(module);
        saveModulesToPrefs();
        if (mDatabase != null) {
            mDatabase.child("modules").child(module.getId()).setValue(module);
        }
    }

    public void deleteModule(String id) {
        Module found = null;
        for (Module m : modules) {
            if (m.getId().equalsIgnoreCase(id)) {
                found = m;
                break;
            }
        }
        if (found != null) {
            modules.remove(found);
            saveModulesToPrefs();
            if (mDatabase != null) {
                mDatabase.child("modules").child(id).removeValue();
            }
            
            // Delete child questions
            List<Question> toDelete = new ArrayList<>();
            for (Question q : questions) {
                if (q.getModuleId().equalsIgnoreCase(id)) {
                    toDelete.add(q);
                }
            }
            for (Question q : toDelete) {
                deleteQuestion(q.getId());
            }
        }
    }

    public List<Question> getQuestionsByModule(String moduleId) {
        List<Question> result = new ArrayList<>();
        for (Question q : questions) {
            if (q.getModuleId().equalsIgnoreCase(moduleId.trim())) result.add(q);
        }
        return result;
    }
    
    public void addQuestion(Question question) {
        // Avoid duplicates
        for (Question q : questions) {
            if (q.getId().equalsIgnoreCase(question.getId())) return;
        }
        questions.add(question);
        saveQuestionsToPrefs();
        if (mDatabase != null) {
            mDatabase.child("questions").child(question.getId()).setValue(question);
        }
    }

    public void deleteQuestion(String id) {
        Question found = null;
        for (Question q : questions) {
            if (q.getId().equalsIgnoreCase(id)) {
                found = q;
                break;
            }
        }
        if (found != null) {
            questions.remove(found);
            saveQuestionsToPrefs();
            if (mDatabase != null) {
                mDatabase.child("questions").child(id).removeValue();
            }
        }
    }

    public void deleteUser(String username) {
        User found = null;
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                found = u;
                break;
            }
        }
        // Don't allow deleting self
        if (found != null && (currentUser == null || !currentUser.getUsername().equalsIgnoreCase(username))) {
            users.remove(found);
            saveUsersToPrefs();
            if (mDatabase != null) {
                mDatabase.child("users").child(sanitizeEmailKey(username)).removeValue();
            }
        }
    }

    public void updateUserRole(String username, String newRole) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                u.setRole(newRole);
                saveUsersToPrefs();
                if (mDatabase != null) {
                    mDatabase.child("users").child(sanitizeEmailKey(username)).setValue(u);
                }
                
                // If it's current user, update session as well
                if (currentUser != null && currentUser.getUsername().equalsIgnoreCase(username)) {
                    currentUser.setRole(newRole);
                    prefs.edit().putString("current_role", newRole).apply();
                }
                break;
            }
        }
    }

    public void updateUserPassword(String username, String newPassword) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                u.setPassword(newPassword);
                saveUsersToPrefs();
                if (mDatabase != null) {
                    mDatabase.child("users").child(sanitizeEmailKey(username)).setValue(u);
                }
                
                // If it's current user, update session as well
                if (currentUser != null && currentUser.getUsername().equalsIgnoreCase(username)) {
                    currentUser.setPassword(newPassword);
                }
                break;
            }
        }
    }

    public List<Module> getAllModules() {
        return modules;
    }

    public List<Question> getAllQuestions() {
        return questions;
    }

    public List<Question> getRandomQuestions(int count) {
        if (questions.isEmpty()) return new ArrayList<>();
        List<Question> shuffled = new ArrayList<>(questions);
        java.util.Collections.shuffle(shuffled);
        return shuffled.subList(0, Math.min(count, shuffled.size()));
    }

    public static String sanitizeEmailKey(String email) {
        if (email == null) return "anonymous";
        return email.replace(".", "_")
                    .replace("@", "_")
                    .replace("$", "_")
                    .replace("#", "_")
                    .replace("[", "_")
                    .replace("]", "_")
                    .replace("/", "_");
    }

    private void syncWithFirebase() {
        if (mDatabase == null) return;

        // 1. Sync Courses
        mDatabase.child("courses").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Course> remoteCourses = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Course course = postSnapshot.getValue(Course.class);
                    if (course != null) {
                        remoteCourses.add(course);
                    }
                }
                if (remoteCourses.isEmpty()) {
                    // Firebase is empty, seed it
                    if (courses != null && !courses.isEmpty()) {
                        for (Course c : courses) {
                            mDatabase.child("courses").child(c.getId()).setValue(c);
                        }
                    }
                } else {
                    courses = remoteCourses;
                    saveCoursesToPrefs();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });

        // 2. Sync Modules
        mDatabase.child("modules").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Module> remoteModules = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Module module = postSnapshot.getValue(Module.class);
                    if (module != null) {
                        remoteModules.add(module);
                    }
                }
                if (remoteModules.isEmpty()) {
                    // Firebase is empty, seed it
                    if (modules != null && !modules.isEmpty()) {
                        for (Module m : modules) {
                            mDatabase.child("modules").child(m.getId()).setValue(m);
                        }
                    }
                } else {
                    modules = remoteModules;
                    saveModulesToPrefs();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });

        // 3. Sync Questions
        mDatabase.child("questions").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Question> remoteQuestions = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Question question = postSnapshot.getValue(Question.class);
                    if (question != null) {
                        remoteQuestions.add(question);
                    }
                }
                if (remoteQuestions.isEmpty()) {
                    // Firebase is empty, seed it
                    if (questions != null && !questions.isEmpty()) {
                        for (Question q : questions) {
                            mDatabase.child("questions").child(q.getId()).setValue(q);
                        }
                    }
                } else {
                    questions = remoteQuestions;
                    saveQuestionsToPrefs();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });

        // 4. Sync Users
        mDatabase.child("users").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<User> remoteUsers = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    User user = postSnapshot.getValue(User.class);
                    if (user != null) {
                        remoteUsers.add(user);
                    }
                }
                if (remoteUsers.isEmpty()) {
                    // Firebase is empty, seed it
                    if (users != null && !users.isEmpty()) {
                        for (User u : users) {
                            String sanitizedKey = sanitizeEmailKey(u.getUsername());
                            mDatabase.child("users").child(sanitizedKey).setValue(u);
                        }
                    }
                } else {
                    users = remoteUsers;
                    saveUsersToPrefs();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }
}

