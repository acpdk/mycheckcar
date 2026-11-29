# Roadmap

What is planned next, in the same spirit as OBDNex: the data stays on the phone, no accounts, no cloud copy, no location, and anything shared is anonymous, opt-in and listed in "Shared data".

## Next

### Photos of receipts and invoices

Attach one or more photos to any entry (fill-up, service or expense) to keep the receipt with the cost.

- Taken with the camera or picked from the gallery through the system pickers, so the app asks for no camera or storage permission it does not need.
- Stored in the app's private files, never in the gallery or the cloud, and outside the system backup like the rest of the data.
- Downscaled and recompressed (about 1600 px, JPEG) to keep the app small; a thumbnail on the entry and a full-screen viewer.
- Deleted with the entry, with "Delete all data", and never part of the anonymous reports.
- The CSV export stays text-only; a later "Export with photos" can produce a ZIP with the CSV and the images.

### PDF report per vehicle and period

A report to keep, print or hand over when selling the car: one vehicle, a period (this year, last year, a custom range or everything).

- Vehicle details, totals by type, consumption, cost per km, distance, the monthly chart and the full list of entries, with services highlighted as a maintenance history.
- Generated on the phone (Android `PdfDocument`, iOS `UIGraphicsPDFRenderer`) and handed to the share sheet, like the CSV export. Nothing is uploaded.
- The plate is included only if the user turns it on before generating, as OBDNex does with the VIN.

## Later

- Show the community service prices and intervals next to each reminder.
- CSV import from other apps (Fuelio, Drivvo, Spritmonitor), mapped to MyCheckCar's columns.
- Custom expense and service categories.
- Miles and gallons.

## Waiting on others

- The website with the privacy policy and terms at `https://mycheckcar.com/en/legal/privacy` and `/terms`.
- The server at `https://api.mycheckcar.com`, then a test of sharing against it on a device.
- A run on iOS (the code compiles on Linux, but linking and running need a Mac).
