# Phase 1 passenger smoke test

Nothing in this file has been run on a phone or an emulator. Run it yourself. The emulator is `emulator-5554`. From the emulator, the computer is `10.0.2.2`. `LAT` and `LNG` are the coordinates you choose.

The receipt address is configurable. The current value is `http://localhost:8083`.

```text
adb -s emulator-5554 shell input keyevent KEYCODE_WAKEUP
adb -s emulator-5554 shell am start -n ao.ridehailing.passenger/.MainActivity
mosquitto_pub -h 127.0.0.1 -p 1883 -t passenger/PASSENGER_ID/ride-request -m '{"type":"ride.request","messageId":"m1","payload":{"rideId":"RIDE_ID","passengerId":"PASSENGER_ID","paymentMethod":"CASH","pickup":{"lat":LAT,"lng":LNG,"address":"PICKUP"},"destination":{"lat":LAT,"lng":LNG,"address":"DROP"}}}'
mosquitto_pub -h 127.0.0.1 -p 1883 -t passenger/PASSENGER_ID/ride-status -m '{"type":"ride.payment.cash_received","messageId":"m2","payload":{"rideId":"RIDE_ID","fare":"13850.00"}}'
```

Payment choices on the request screen are cash and Multicaixa reference. Card and wallet are not in that switch.
