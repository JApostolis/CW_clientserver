# Smart Campus Sensor & Room Management API

This is my coursework submission for 5COSC022W Client-Server Architectures at the University of Westminster. The project is a RESTful API built using JAX-RS (Jersey) and deployed on Apache Tomcat 9. It manages Rooms and Sensors across a university campus and supports recording sensor readings over time.


## Project Structure

```
src/main/java/com/smartcampus/
-smartcampusapi.resource/
  -JakartaEE8Resource.java
- application/
  - SmartCampusApp.java
- exception/
  - RoomNotEmptyException.java
  - LinkedResourceNotFoundException.java
  - SensorUnavailableException.java
  - ValidationException.java
  - RoomNotEmptyExceptionMapper.java
  - LinkedResourceNotFoundExceptionMapper.java
  - SensorUnavailableExceptionMapper.java
  - ValidationExceptionMapper.java
  - NotFoundExceptionMapper.java
  - BadRequestExceptionMapper.java
  - GlobalExceptionMapper.java
  - LoggingFilter.java
- model/
  - ErrorResponse.java
  - Room.java
  - Sensor.java
  - SensorReading.java
- resource/
  - DiscoveryResource.java
  - RoomResource.java
  - SensorResource.java
  - SensorReadingResource.java
- store/
  - DataStore.java
src/main/webapp/WEB-INF/
- web.xml
```

## How to Build and Run

### What you need
- Apache NetBeans 18
- Apache Tomcat 9 added to NetBeans under the Services tab
- Java JDK 8 or above
- Maven (comes with NetBeans)


## Sample curl Commands

```bash
# 1. Discovery endpoint
curl http://localhost:8080/SmartCampusAPI/api/v1

# 2. Get all rooms (returns seeded rooms LIB-301, LAB-101, HALL-01)
curl http://localhost:8080/SmartCampusAPI/api/v1/rooms

# 3. Create a new room
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"SCI-201","name":"Science Block Lab","capacity":40}'

# 4. Get a specific room
curl http://localhost:8080/SmartCampusAPI/api/v1/rooms/LIB-301

# 5. Try to delete a room that still has sensors - returns 409 Conflict
curl -X DELETE http://localhost:8080/SmartCampusAPI/api/v1/rooms/LIB-301

# 6. Delete a room with no sensors - returns 204 No Content
curl -X DELETE http://localhost:8080/SmartCampusAPI/api/v1/rooms/SCI-201

# 7. Get all sensors
curl http://localhost:8080/SmartCampusAPI/api/v1/sensors

# 8. Filter sensors by type
curl "http://localhost:8080/SmartCampusAPI/api/v1/sensors?type=CO2"

# 9. Try to register a sensor with a roomId that doesn't exist - returns 422
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEST-999","type":"Temperature","status":"ACTIVE","currentValue":0.0,"roomId":"FAKE-ROOM"}'

# 10. Register a valid sensor in an existing room
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEMP-002","type":"Temperature","status":"ACTIVE","currentValue":18.0,"roomId":"LAB-101"}'

# 11. Get all readings for TEMP-001 (has 3 seeded readings)
curl http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings

# 12. Post a new reading to TEMP-001 (also updates currentValue on the sensor)
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":23.4}'

# 13. Try to post a reading to a MAINTENANCE sensor - returns 403 Forbidden
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/OCC-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":5.0}'

# 14. Get a specific reading by its ID (replace {readingId} with an actual UUID from step 12)
curl http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings/{readingId}

# 15. Hit an unknown route - returns 404 JSON not an HTML page
curl http://localhost:8080/SmartCampusAPI/api/v1/doesnotexist
```


## Report - Question Answers

### Part 1.1 - JAX-RS resource lifecycle and managing in-memory data

In JAX-RS, a new instance of the resource class is created for every incoming HTTP request by default. This is known as per-request scope. It means that any instance fields declared directly on the resource class are not shared between requests - they are created fresh and thrown away after each request finishes.

This matters a lot for data management. If I had stored rooms and sensors as instance fields on RoomResource or SensorResource, the data would be lost the moment each request ended, which would make the API useless. To fix this I used a singleton DataStore class. It holds two ConcurrentHashMaps - one for rooms and one for sensors - and a static getInstance() method so every resource class always accesses the same shared object regardless of when it gets instantiated. The data lives on the singleton, not on the resource class, so it persists across all requests for as long as the server is running.

Thread safety also matters here. JAX-RS can handle multiple requests at the same time, and since each request gets its own resource instance but they all call into the same DataStore, two threads could try to write to the same map at the same time. With a regular HashMap this would cause a ConcurrentModificationException or silently lose data. I used ConcurrentHashMap to prevent this because it handles concurrent reads and writes internally without needing extra synchronisation code around every operation.

---

### Part 1.2 - Why HATEOAS is considered a hallmark of advanced RESTful design

HATEOAS stands for Hypermedia as the Engine of Application State. The idea is that instead of just returning raw data, the API also includes links in its responses telling the client what it can do next or where it can go from the current state. My discovery endpoint at GET /api/v1 does this - it returns the API name, version and contact details but also a resources map with the paths to /api/v1/rooms and /api/v1/sensors.

The benefit compared to just having static documentation is that the API becomes self-describing. A client can start at the discovery URL and find everything it needs just by following the links in the responses, without needing to know any paths in advance. This also means if the URL structure changes on the server side, any client that follows links rather than hard-coding paths will automatically get the updated ones. Static docs go out of date; links in responses are always current because they come straight from the server at the moment the request is made.

---

### Part 2.1 - Returning only IDs versus returning full room objects

If you return only IDs from GET /api/v1/rooms, the response is smaller and faster to transfer. But it forces the client to make a separate GET request for each ID to get any useful information about a room. With 50 rooms that would be 51 HTTP requests total, which is slow and puts unnecessary load on the server. This is usually called the N+1 problem.

Returning full room objects means a bigger payload but the client gets everything it needs in one round trip. For this API where room objects are fairly small - just an id, name, capacity and a list of sensor IDs - returning full objects is clearly the better choice. The only time returning just IDs would make sense is if the objects were very large, or if you were building pagination or a search feature where the client only needs to know what exists before deciding what to fetch in detail.

---

### Part 2.2 - Is the DELETE operation idempotent in this implementation?

Yes it is. The HTTP specification says an operation is idempotent if calling it multiple times produces the same server state as calling it once.

In my implementation, the first DELETE /api/v1/rooms/{roomId} for a room with no sensors removes it and returns 204 No Content. If you send the exact same request again, the room is already gone, the code hits the null check at the top of the method, finds nothing to do, and returns 204 No Content again. The server state is identical either way - the room does not exist. The response code is also the same, so the client has no way to tell the difference between the first and second call.

The only case where this would break idempotency is if the delete had side effects on unrelated data, but in this implementation it does not - it only removes the room itself.

---

### Part 3.1 - What happens when a client sends data in the wrong format

The @Consumes(MediaType.APPLICATION_JSON) annotation on my POST methods tells Jersey that the method only accepts request bodies where the Content-Type header is application/json. If a client sends text/plain or application/xml instead, Jersey rejects the request before it even reaches my method and returns HTTP 415 Unsupported Media Type automatically.

I do not write any code to check this myself - the framework handles it entirely. Jersey looks at the incoming Content-Type header, checks if there is a message body reader registered that can handle that type for the target method, finds there is not one, and sends back the 415 response. This is useful because it means malformed or incorrectly typed requests are filtered out at the API boundary before they can cause any problems inside the business logic. In my API the GlobalExceptionMapper also catches any related exception to make sure the error always comes back as a JSON response rather than an HTML error page.

---

### Part 3.2 - Why @QueryParam is better than putting the type in the URL path

Using GET /api/v1/sensors?type=CO2 is the correct approach because a URL path is meant to identify a resource, not describe filtering criteria. The collection of all sensors is the resource and /api/v1/sensors is its identifier. The type=CO2 part is just a modifier on how that collection is returned - an optional filter. Query parameters are the right mechanism for this in REST.

If I had used /api/v1/sensors/type/CO2 instead it would imply that type is a sub-resource of sensors, which makes no semantic sense. It would also make the API harder to extend - adding a second filter would need its own path segment and its own route handler. With query parameters I can just add another @QueryParam annotation and combinations like ?type=CO2 already work without any extra routing. The query parameter approach is also more familiar to clients since it follows the same convention used by almost every public API for search and filtering.

---

### Part 4.1 - Benefits of the sub-resource locator pattern

The sub-resource locator pattern is where a resource class has a method that returns an instance of another class rather than a response. JAX-RS then passes the remaining URL to that returned object for further handling. In my API, SensorResource has a method annotated with @Path("/{sensorId}/readings") that just does return new SensorReadingResource(sensorId). Jersey takes that object and continues routing through it to handle the readings endpoints.

The main benefit is that it keeps each class focused on one thing. SensorResource handles sensor CRUD and SensorReadingResource handles reading history - they do not interfere with each other. If I had put all the reading endpoints inside SensorResource, that class would end up with too many methods covering two different concerns and would quickly become hard to read and maintain. The pattern also makes the URL hierarchy clear in the code structure - you can tell just from looking at the class names that readings are a child of sensors. In a larger real-world API with many nested resources this separation becomes essential.

---

### Part 5.2 - Why HTTP 422 is more semantically correct than HTTP 404 here

HTTP 404 Not Found means the URL the client requested was not found on the server. But when a client POSTs to /api/v1/sensors, that URL exists and works fine. Returning 404 would suggest the /sensors endpoint itself does not exist, which is wrong and would confuse the client.

The real problem is that the roomId field inside the JSON body points to a room that does not exist in the system. The request URL is valid, the JSON is correctly formatted, but the content cannot be processed because of a missing reference. HTTP 422 Unprocessable Entity was designed exactly for this situation - the server understood the request structure but cannot fulfil it because of a logical issue in the payload. Using 422 tells the client to look at the value of roomId in their JSON and fix that, not to change the URL they are calling.

---

### Part 5.4 - Security risks of exposing stack traces to clients

A raw Java stack trace in an API response gives an attacker a lot of information they would not otherwise have. It shows the full class and package names, which reveals the internal structure of the application and what frameworks are being used. It shows library names and version numbers, which can be looked up in vulnerability databases to find known exploits for those exact versions. It also shows file paths and line numbers which help an attacker work out where weaknesses might be in the code. In some cases exception messages also include variable values or query strings that could contain sensitive data.

My GlobalExceptionMapper catches all unhandled exceptions before anything like this can reach the client. It logs the full exception server-side where only I can see it, and sends back a plain generic 500 message to the client that says nothing about what actually went wrong. The client knows an error happened but has no information they could use to exploit the system.

---

### Part 5.5 - Why filters are better than adding Logger calls to every method

If I added Logger.info() calls manually inside every resource method, the logging would be inconsistent. Every time I add a new endpoint I would have to remember to include the log statements, and if I forget then that endpoint produces no logs at all. If I ever want to change the format - for example to add a timestamp or a request ID - I would have to update every single method one by one, which is tedious and easy to get wrong.

The LoggingFilter class solves this by sitting at the framework level and intercepting every request and response automatically. It implements both ContainerRequestFilter and ContainerResponseFilter in a single @Provider class, so every endpoint in the API gets consistent logging with no extra code needed in the resource methods. Adding a new endpoint tomorrow means it is automatically logged, with no extra work. Resource methods stay focused on business logic and the filter handles the logging concern separately in one place.
