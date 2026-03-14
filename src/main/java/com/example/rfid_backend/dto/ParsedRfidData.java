
package com.example.rfid_backend.dto;

public class ParsedRfidData {
    private final String readerIdentifier; 
    private final String rfidUid;

    public ParsedRfidData(String readerIdentifier, String rfidUid) {
        this.readerIdentifier = readerIdentifier;
        this.rfidUid = rfidUid;
    }

    public String getReaderIdentifier() {
        return readerIdentifier;
    }

    public String getRfidUid() {
        return rfidUid;
    }

    @Override
    public String toString() {
        return "ParsedRfidData{" +
               "readerIdentifier='" + readerIdentifier + '\'' +
               ", rfidUid='" + rfidUid + '\'' +
               '}';
    }
}