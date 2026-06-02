import 'package:flutter/material.dart';

void main() {
  runApp(const DeliveryDispatchApp());
}

enum StaffRole {
  driver('Driver', Icons.local_shipping_outlined),
  warehouse('Warehouse', Icons.inventory_2_outlined),
  manager('Manager', Icons.query_stats_outlined),
  customer('Customer', Icons.person_pin_circle_outlined);

  const StaffRole(this.label, this.icon);

  final String label;
  final IconData icon;
}

class DeliveryDispatchApp extends StatefulWidget {
  const DeliveryDispatchApp({super.key});

  @override
  State<DeliveryDispatchApp> createState() => _DeliveryDispatchAppState();
}

class _DeliveryDispatchAppState extends State<DeliveryDispatchApp> {
  StaffRole selectedRole = StaffRole.driver;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Delivery Dispatch',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: const Color(0xFF008F7A)),
        useMaterial3: true,
      ),
      home: Scaffold(
        appBar: AppBar(
          title: const Text('Delivery Dispatch'),
          actions: const [
            Padding(
              padding: EdgeInsets.only(right: 16),
              child: Center(child: Text('Local profile')),
            ),
          ],
        ),
        body: SafeArea(
          child: Row(
            children: [
              NavigationRail(
                selectedIndex: StaffRole.values.indexOf(selectedRole),
                onDestinationSelected: (index) {
                  setState(() => selectedRole = StaffRole.values[index]);
                },
                labelType: NavigationRailLabelType.all,
                destinations: [
                  for (final role in StaffRole.values)
                    NavigationRailDestination(
                      icon: Icon(role.icon),
                      label: Text(role.label),
                    ),
                ],
              ),
              const VerticalDivider(width: 1),
              Expanded(child: RoleWorkspace(role: selectedRole)),
            ],
          ),
        ),
      ),
    );
  }
}

class RoleWorkspace extends StatelessWidget {
  const RoleWorkspace({required this.role, super.key});

  final StaffRole role;

  @override
  Widget build(BuildContext context) {
    final content = switch (role) {
      StaffRole.driver => const [
        ActionTile(
          title: 'Assigned route',
          value: '8 stops',
          detail: 'Consent GPS session ready',
        ),
        ActionTile(
          title: 'Next stop',
          value: 'DL-10018',
          detail: 'OTP + photo + signature required',
        ),
        ActionTile(
          title: 'Offline queue',
          value: '0 events',
          detail: 'Replay with idempotency keys',
        ),
      ],
      StaffRole.warehouse => const [
        ActionTile(
          title: 'Inbound queue',
          value: '42 packages',
          detail: 'Receive and bin scan',
        ),
        ActionTile(
          title: 'Manifest',
          value: 'North-03',
          detail: 'Sort, bag, load',
        ),
        ActionTile(
          title: 'Exceptions',
          value: '3 items',
          detail: 'Damaged, missing, return',
        ),
      ],
      StaffRole.manager => const [
        ActionTile(
          title: 'SLA risk',
          value: '9 orders',
          detail: '2 critical exceptions',
        ),
        ActionTile(
          title: 'COD settlement',
          value: '₹46,200',
          detail: 'Pending reconciliation',
        ),
        ActionTile(
          title: 'Driver status',
          value: '36 online',
          detail: '24 active tracking sessions',
        ),
      ],
      StaffRole.customer => const [
        ActionTile(
          title: 'Tracking link',
          value: 'DL-10018',
          detail: 'ETA and delivery history',
        ),
        ActionTile(
          title: 'Delivery proof',
          value: 'OTP',
          detail: 'Confirm delivery at doorstep',
        ),
        ActionTile(
          title: 'Issue reporting',
          value: 'Enabled',
          detail: 'Failed attempt and support notes',
        ),
      ],
    };

    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
        Text(
          role.label,
          style: Theme.of(
            context,
          ).textTheme.headlineMedium?.copyWith(fontWeight: FontWeight.w800),
        ),
        const SizedBox(height: 4),
        const Text(
          'Connect by tenant URL, self-host QR, Google sign-in, Apple sign-in, or password.',
        ),
        const SizedBox(height: 16),
        ...content,
        const SizedBox(height: 16),
        FilledButton.icon(
          onPressed: () {},
          icon: const Icon(Icons.sync_outlined),
          label: const Text('Sync now'),
        ),
      ],
    );
  }
}

class ActionTile extends StatelessWidget {
  const ActionTile({
    required this.title,
    required this.value,
    required this.detail,
    super.key,
  });

  final String title;
  final String value;
  final String detail;

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.only(bottom: 10),
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
      child: ListTile(
        title: Text(title),
        subtitle: Text(detail),
        trailing: Text(
          value,
          style: Theme.of(
            context,
          ).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w800),
        ),
      ),
    );
  }
}
