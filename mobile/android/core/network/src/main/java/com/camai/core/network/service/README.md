# API services

Future Retrofit service interfaces live in this package (one interface per
backend domain: auth, learning, practice, lab, notes, progress, sync).

Rules:

- Every call goes through `POST /lesan` with the Lesan envelope
  (`service`, `model`, `act`, `details { set, get }`) until a generated typed
  client replaces the hand-written interface.
- Keep backend DTOs in this module and map them to domain models in `:data`.
- Never expose backend secrets in the APK.
- Do not add real endpoints until the contract has been verified against the
  backend and the feature phase starts.
