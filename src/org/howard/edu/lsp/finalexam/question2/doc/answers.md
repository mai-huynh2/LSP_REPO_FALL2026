# Question 2

Ngoc-Mai Huynh

## Part C: Design explanation and justification

I used Factory Method for document creation and Singleton for the shared registry.

`Document` is the product interface, and `PDFDocument`, `WordDocument`, and `TextDocument` are its concrete products. Each product implements `generate()` and returns its original generation message.

`DocumentGenerator` is the abstract creator. It declares the protected factory method `createDocument()`. `PDFDocumentGenerator`, `WordDocumentGenerator`, and `TextDocumentGenerator` override that method to construct the appropriate product. The inherited `generate()` operation uses the returned object through the `Document` interface. It does not compare document-type strings or know which concrete product was created.

Factory Method separates constructing a format-specific object from using it. The client chooses a concrete generator, such as `new PDFDocumentGenerator()`, and calls its inherited `generate()` method. This replaces the original string-based `generate(String)` API, which the question allows. Adding a format does not require extending an if/else chain or modifying existing concrete creators.

`DocumentRegistry` is a final class with a private constructor and one private static final instance. `getInstance()` always returns that object. Application code cannot call its constructor or subclass it to create another registry. Class initialization creates the instance once, and synchronized count methods protect updates and reads if generators are used by multiple threads.

Every `DocumentGenerator` initializes its private registry reference through `DocumentRegistry.getInstance()`. Its final `generate()` method creates a document, obtains a successful non-null generation message, and then calls `recordDocument()` exactly once. If creation or generation throws an exception, or returns null, execution never reaches that increment. Keeping this operation final prevents concrete creators from accidentally bypassing the shared counting sequence.

The patterns solve different parts of the problem. Factory Method determines which document object is created. Singleton makes all creators use the same counting object. The common generation operation connects them, so adding a format keeps the existing count behavior. The test `testApplicationWideDocumentCount` reads the initial count, generates three documents through three creators, and checks that the difference is exactly three. It also checks that all generators report the same final count and that a failing document does not increase it. It never assumes that the registry begins at zero.

The shared registry introduces application-wide mutable state, so tests need to account for previous generations. That is why the count test uses an initial-count snapshot instead of resetting the Singleton or depending on test order.

## Part D: HTML and CSV

I would add four classes in the Question 2 package:

- `HTMLDocument` implements `Document` and supplies its `generate()` message.
- `CSVDocument` implements `Document` and supplies its `generate()` message.
- `HTMLDocumentGenerator` extends `DocumentGenerator`; its `createDocument()` returns a new `HTMLDocument`.
- `CSVDocumentGenerator` extends `DocumentGenerator`; its `createDocument()` returns a new `CSVDocument`.

Application setup or client code would construct the new generators when those formats are requested. No existing product class, concrete creator, interface, or registry method needs modification. Both new creators inherit `DocumentGenerator.generate()` and `getDocumentCount()`, so successful generations increase the same registry count. I would add message tests for HTML and CSV and a count test mixing the new formats with the existing ones.
