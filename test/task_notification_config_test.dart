import 'dart:convert';

import 'package:background_downloader/background_downloader.dart';
import 'package:flutter_test/flutter_test.dart';

// [DLCT] The absolute-progress basis of a per-task notification: the bytes
// already on the server before the task, and the whole file's length.
void main() {
  const running = TaskNotification('Uploading', '{progress}');

  Map<String, dynamic> roundTrip(TaskNotificationConfig config) =>
      jsonDecode(jsonEncode(config.toJson())) as Map<String, dynamic>;

  test('basis is null by default and serializes as null', () {
    final config = TaskNotificationConfig(running: running);
    expect(config.progressBaseBytes, isNull);
    expect(config.progressTotalBytes, isNull);
    final json = roundTrip(config);
    expect(json.containsKey('progressBaseBytes'), isTrue);
    expect(json.containsKey('progressTotalBytes'), isTrue);
    expect(json['progressBaseBytes'], isNull);
    expect(json['progressTotalBytes'], isNull);
  });

  test('basis round-trips through JSON', () {
    final config = TaskNotificationConfig(
      running: running,
      progressBar: true,
      progressBaseBytes: 621285303,
      progressTotalBytes: 1073741824,
    );
    final json = roundTrip(config);
    expect(json['progressBaseBytes'], 621285303);
    expect(json['progressTotalBytes'], 1073741824);
    expect(json['progressBar'], isTrue);
  });

  test('a basis above 2^31 round-trips exactly', () {
    final config = TaskNotificationConfig(
      running: running,
      progressBaseBytes: 3000000000,
      progressTotalBytes: 5000000000,
    );
    final json = roundTrip(config);
    expect(json['progressBaseBytes'], 3000000000);
    expect(json['progressTotalBytes'], 5000000000);
  });

  test('configureNotificationForTask passes the basis into the config', () {
    final task = UploadTask(url: 'https://example.com/up', filename: 'a.mp4');
    final downloader = FileDownloader();
    downloader.configureNotificationForTask(
      task,
      running: running,
      progressBar: true,
      progressBaseBytes: 100,
      progressTotalBytes: 400,
    );
    final config = downloader.downloaderForTesting.notificationConfigForTask(task);
    expect(config, isNotNull);
    expect(config!.progressBaseBytes, 100);
    expect(config.progressTotalBytes, 400);
  });

  test('only one of base and total is rejected', () {
    expect(
      () => TaskNotificationConfig(running: running, progressBaseBytes: 1),
      throwsA(isA<AssertionError>()),
    );
    expect(
      () => TaskNotificationConfig(running: running, progressTotalBytes: 1),
      throwsA(isA<AssertionError>()),
    );
  });

  test('a negative base or a base above the total is rejected', () {
    expect(
      () => TaskNotificationConfig(
        running: running,
        progressBaseBytes: -1,
        progressTotalBytes: 10,
      ),
      throwsA(isA<AssertionError>()),
    );
    expect(
      () => TaskNotificationConfig(
        running: running,
        progressBaseBytes: 11,
        progressTotalBytes: 10,
      ),
      throwsA(isA<AssertionError>()),
    );
  });
}
