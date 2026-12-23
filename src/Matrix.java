import com.google.zxing.*;
import com.google.zxing.client.result.*;
import java.util.*;

public class Matrix {
  static String q(Object o) {
    if (o == null) { return "-"; }
    if (o instanceof String[]) { StringBuilder b = new StringBuilder("["); for (String s : (String[]) o) { b.append(q(s)).append('|'); } return b.append(']').toString(); }
    return o.toString().replace("\\", "\\\\").replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t");
  }
  static void run(String name, String text) {
    ParsedResult r = ResultParser.parseResult(new Result(text, null, null, BarcodeFormat.QR_CODE));
    StringBuilder b = new StringBuilder(name + " => " + r.getType());
    if (r instanceof AddressBookParsedResult) {
      AddressBookParsedResult a = (AddressBookParsedResult) r;
      b.append(" N=" + q(a.getNames()) + " NICK=" + q(a.getNicknames()) + " TEL=" + q(a.getPhoneNumbers()) + " MAIL=" + q(a.getEmails())
        + " ADR=" + q(a.getAddresses()) + " ORG=" + q(a.getOrg()) + " T=" + q(a.getTitle()) + " URL=" + q(a.getURLs())
        + " BDAY=" + q(a.getBirthday()) + " GEO=" + q(a.getGeo()) + " IMPP=" + q(a.getInstantMessenger()) + " NOTE=" + q(a.getNote()));
    } else if (r instanceof CalendarParsedResult) {
      CalendarParsedResult c = (CalendarParsedResult) r;
      b.append(" S=" + q(c.getSummary()) + " ST=" + c.getStartTimestamp() + " E=" + c.getEndTimestamp() + " LOC=" + q(c.getLocation())
        + " ORG=" + q(c.getOrganizer()) + " ATT=" + q(c.getAttendees()) + " DESC=" + q(c.getDescription()) + " GEO=" + c.getLatitude() + "," + c.getLongitude());
    } else { b.append(" ").append(q(r.getDisplayResult())); }
    System.out.println(b);
  }
  public static void main(String[] x) {
    Map<String, String> v = new LinkedHashMap<>();
    String[] props = {"N:Doe;Jo@hn;;;", "FN:John @Doe", "NICKNAME:Jo@hnny,JD", "ADR:;;123 Main@ St;Springfield;IL;62701;USA", "ORG:Acme@ Inc;Dept", "TITLE:Senior@ Eng",
      "URL:https://example.com/lo@ng", "TEL:+1555@1234", "TEL;VALUE=uri:tel:+1-555@-1234", "EMAIL:john@@example.com", "BDAY:1980@0101", "GEO:12.5@,3.5", "IMPP:xmpp:a@@b.c", "NOTE:foo@ bar\\nbaz\\"};
    for (String p : props) {
      for (String ws : new String[] {" ", "\t"}) {
        v.put("fold" + (ws.equals(" ") ? "SP " : "TAB ") + p, "BEGIN:VCARD\n" + p.replaceFirst("@", "\n" + ws) + "\nEND:VCARD");
      }
      v.put("nofold " + p, "BEGIN:VCARD\n" + p.replaceFirst("@", "") + "\nEND:VCARD");
    }
    String b = "BEGIN:VCARD\nVERSION:3.0\nFN:A B\n";
    String e = "\nTEL:555\nEND:VCARD";
    v.put("multi folds", b + "NOTE:a\n b\n c\n\td" + e);
    v.put("fold two spaces", b + "NOTE:foo\n  bar" + e);
    v.put("blank line with space", b + "NOTE:foo\n " + e);
    v.put("blank ws line mid", b + "NOTE:foo\n \n bar" + e);
    v.put("truly empty line", b + "NOTE:foo\n" + e);
    v.put("fold on empty value", b + "NOTE:\n foo" + e);
    v.put("BAD indented text lines", b + "NOTE:Line one\n Line two\n Line three" + e);
    v.put("BAD indented address", b + "ADR:;;1 Main St\n Springfield\n IL" + e);
    v.put("BAD unindented second line", b + "NOTE:Line one\nLine two" + e);
    v.put("BAD all props indented", "BEGIN:VCARD\n VERSION:3.0\n FN:A B\n TEL:555\n EMAIL:a@b.c\n END:VCARD");
    v.put("BAD one prop indented", b + "TEL:556\n EMAIL:a@b.c" + e);
    v.put("BAD trailing space prop", b + "TEL:556 \nEMAIL:a@b.c " + e);
    v.put("BAD indented END", "BEGIN:VCARD\nFN:A B\nTEL:555\n END:VCARD");
    v.put("BAD tel list", b + "TEL:556\n 557" + e);
    v.put("escaped newline then fold", b + "NOTE:foo\\n\n  bar" + e);
    v.put("fold inside escape", b + "NOTE:foo\\\n nbar" + e);
    v.put("fold in param", b + "TEL;TYPE=\n CELL:556" + e);
    v.put("QP soft break", b + "NOTE;ENCODING=QUOTED-PRINTABLE:a=20=\nb=0Ac" + e);
    v.put("QP soft break + space", b + "NOTE;ENCODING=QUOTED-PRINTABLE:a=\n b" + e);
    v.put("QP fold", b + "ADR;ENCODING=QUOTED-PRINTABLE;CHARSET=UTF-8:;;a=C3=A9\n b;c" + e);
    v.put("PHOTO b64 folded", b + "PHOTO;ENCODING=b;TYPE=JPEG:/9j/4AAQ\n SkZJRgABAQ\n AAAQABAAD==" + e);
    v.put("PHOTO b64 2.1", b + "PHOTO;JPEG;ENCODING=BASE64:/9j/4AAQ\n SkZJRgAB\n\n" + e);
    v.put("fold at EOF", b + "NOTE:foo\n bar");
    String c = "BEGIN:VCALENDAR\nBEGIN:VEVENT\n";
    String f = "\nEND:VEVENT\nEND:VCALENDAR";
    for (String ws : new String[] {" ", "\t"}) {
      String w = "\n" + ws;
      v.put("ev all " + q(ws), c + "SUMMARY:Sum" + w + "mary\nDTSTART:20080504" + w + "T123456Z\nDTEND:20080505T12" + w + "3456Z\nLOCATION:Ro" + w + "om\\, 1\nORGANIZER:mailto:bob@" + w
        + "example.org\nATTENDEE:mail" + w + "to:al@example.org\nDESCRIPTION:long" + w + " text\nGEO:-12.3" + w + "45;-45.678" + f);
    }
    v.put("ev desc", c + "DTSTART:20080504T123456Z\nDESCRIPTION:a\n b\n c" + f);
    v.put("ev dtstart fold", c + "DTSTART:20080504\n T123456Z" + f);
    v.put("ev duration fold", c + "DTSTART:20080504T123456Z\nDURATION:P\n 1D" + f);
    v.put("ev geo fold", c + "DTSTART:20080504T123456Z\nGEO:-12.3\n 45;-45.678" + f);
    v.put("ev BAD indented props", "BEGIN:VEVENT\n SUMMARY:x\n DTSTART:20080504T123456Z\n END:VEVENT");
    v.put("ev BAD indented after start", "BEGIN:VEVENT\nDTSTART:20080504T123456Z\n SUMMARY:x\nEND:VEVENT");
    v.put("ev BAD indented desc", c + "DTSTART:20080504T123456Z\nDESCRIPTION:Line one\n Line two" + f);
    v.put("MECARD", "MECARD:N:Doe,John;NOTE:foo\n bar;TEL:555;;");
    v.put("BIZCARD", "BIZCARD:N:Sean;X:Owen;A:123\n Main St;;");
    v.put("plain", "hello\n world");
    v.put("SMTP", "smtp:a@b.c:subj:foo\n bar");
    for (Map.Entry<String, String> t : v.entrySet()) {
      run("LF    " + t.getKey(), t.getValue());
      run("CRLF  " + t.getKey(), t.getValue().replace("\n", "\r\n"));
      StringBuilder m = new StringBuilder(); int k = 0;
      for (char ch : t.getValue().toCharArray()) { if (ch == '\n' && k++ % 2 == 0) { m.append('\r'); } m.append(ch); }
      run("MIXED " + t.getKey(), m.toString());
    }
  }
}
