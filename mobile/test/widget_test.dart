import 'package:delivery_dispatch_mobile/main.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('shows driver workspace by default', (tester) async {
    await tester.pumpWidget(const DeliveryDispatchApp());

    expect(find.text('Driver'), findsWidgets);
    expect(find.text('Assigned route'), findsOneWidget);
    expect(find.text('Sync now'), findsOneWidget);
  });
}
