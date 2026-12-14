package com.dke.logistics.last_mile_delivery.domain;

/** How the driver proves the parcel was handed over. */
public enum ProofType {
    SIGNATURE,   // recipient signs on the driver app
    PHOTO,       // photo of the parcel handed to a person at the door
    SAFE_PLACE   // left in a place the customer authorised, with a photo
}
