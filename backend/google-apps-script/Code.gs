/**
 * VaymetTime feedback receiver.
 * Configure Script Property REPORT_RECIPIENT privately before deployment.
 * Never put the recipient address in the Android app or this public template.
 */
function doPost(e) {
  try {
    var props = PropertiesService.getScriptProperties();
    var recipient = props.getProperty('REPORT_RECIPIENT');
    if (!recipient) return json_({ ok: false, error: 'Receiver is not configured' });

    var raw = e && e.postData && e.postData.contents ? e.postData.contents : '';
    if (!raw || raw.length > 12000) return json_({ ok: false, error: 'Invalid report' });

    var data = JSON.parse(raw);
    var message = String(data.message || '').trim();
    if (message.length < 10 || message.length > 4000) {
      return json_({ ok: false, error: 'Invalid message length' });
    }

    // Global burst protection: no more than 25 reports per minute.
    var cache = CacheService.getScriptCache();
    var key = 'report_count_' + Math.floor(Date.now() / 60000);
    var count = Number(cache.get(key) || 0);
    if (count >= 25) return json_({ ok: false, error: 'Rate limit reached' });
    cache.put(key, String(count + 1), 90);

    var device = [data.manufacturer, data.model].filter(Boolean).join(' ');
    var subject = '[VaymetTime] Отчёт об ошибке' + (device ? ' — ' + device : '');
    var body = [
      'Новый отчёт об ошибке VaymetTime',
      '',
      'Описание:',
      message,
      '',
      'Устройство: ' + (device || 'не указано'),
      'Android: ' + (data.androidVersion || 'не указано'),
      'SDK: ' + (data.sdkInt || 'не указано'),
      'Версия приложения: ' + (data.appVersion || 'не указана'),
      'Код версии: ' + (data.appVersionCode || 'не указан'),
      '',
      'Отправлено: ' + new Date().toISOString()
    ].join('\\n');

    MailApp.sendEmail(recipient, subject, body);
    return json_({ ok: true });
  } catch (err) {
    return json_({ ok: false, error: String(err) });
  }
}

function json_(value) {
  return ContentService.createTextOutput(JSON.stringify(value))
    .setMimeType(ContentService.MimeType.JSON);
}
